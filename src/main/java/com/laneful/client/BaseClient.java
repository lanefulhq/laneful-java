package com.laneful.client;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Shared HTTP handling for {@link LanefulClient} and {@link LanefulOrgClient}.
 */
public abstract class BaseClient {
    
    private static final String API_VERSION = "v1";
    protected static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final String USER_AGENT = "laneful-java/2.0.0";
    
    private final String baseUrl;
    private final String authToken;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    /**
     * Creates a client for baseUrl.
     */
    protected BaseClient(String baseUrl, String authToken, Duration timeout, OkHttpClient httpClient) throws ValidationException {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new ValidationException("Base URL cannot be empty");
        }
        if (authToken == null || authToken.trim().isEmpty()) {
            throw new ValidationException("Auth token cannot be empty");
        }
        
        this.baseUrl = baseUrl.trim();
        this.authToken = authToken.trim();
        
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        this.objectMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        
        this.httpClient = switch (httpClient) {
            case null -> new OkHttpClient.Builder()
                    .connectTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                    .readTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                    .writeTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                    .build();
            case OkHttpClient client -> client;
        };
    }

    /**
     * Returns the API host this client calls.
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    protected static List<Map.Entry<String, String>> query(List<Map.Entry<String, String>> items) {
        return items == null || items.isEmpty() ? null : items;
    }

    protected Map<String, Object> request(
            String method,
            String path,
            Object body,
            List<Map.Entry<String, String>> query
    ) throws ApiException, HttpException {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = request(method, path, body, query, Map.class);
        return data;
    }

    protected <T> T request(
            String method,
            String path,
            Object body,
            List<Map.Entry<String, String>> query,
            Class<T> type
    ) throws ApiException, HttpException {
        try {
            String json = sendRequest(method, path, body, query);
            return objectMapper.readValue(json, type);
        } catch (ApiException | HttpException e) {
            throw e;
        } catch (IOException e) {
            throw new HttpException("Failed to decode JSON response: " + e.getMessage(), 200, e);
        }
    }

    private String sendRequest(
            String method,
            String path,
            Object body,
            List<Map.Entry<String, String>> query
    ) throws ApiException, HttpException {
        try {
            HttpUrl url = buildHttpUrl(path, query);
            Request.Builder builder = new Request.Builder()
                    .url(url)
                    .headers(getDefaultHeaders(body != null));

            if (body != null) {
                String jsonBody = objectMapper.writeValueAsString(body);
                // Leave RequestBody media type null so OkHttp keeps our Content-Type header.
                builder.method(method, RequestBody.create(jsonBody, (MediaType) null));
            } else if ("DELETE".equals(method)) {
                builder.delete();
            } else if ("POST".equals(method) || "PATCH".equals(method) || "PUT".equals(method)) {
                builder.method(method, RequestBody.create("", (MediaType) null));
            } else {
                builder.method(method, null);
            }

            try (Response response = httpClient.newCall(builder.build()).execute()) {
                return handleResponse(response);
            }
        } catch (ApiException | HttpException e) {
            throw e;
        } catch (IOException e) {
            throw new HttpException("HTTP request failed: " + e.getMessage(), 0, e);
        }
    }

    private HttpUrl buildHttpUrl(String path, List<Map.Entry<String, String>> query) throws HttpException {
        HttpUrl parsed = HttpUrl.parse(buildUrl(path));
        if (parsed == null) {
            throw new HttpException("Invalid URL: " + buildUrl(path), 0);
        }
        if (query == null || query.isEmpty()) {
            return parsed;
        }
        HttpUrl.Builder builder = parsed.newBuilder();
        for (Map.Entry<String, String> entry : query) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                builder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }
        return builder.build();
    }
    
    private String buildUrl(String endpoint) {
        String cleanBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String cleanEndpoint = endpoint.startsWith("/") ? endpoint : "/" + endpoint;
        return cleanBaseUrl + "/" + API_VERSION + cleanEndpoint;
    }

    protected static String encodePath(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
    
    private Headers getDefaultHeaders(boolean withJson) {
        Headers.Builder builder = new Headers.Builder()
                .add("Authorization", "Bearer " + authToken)
                .add("Accept", "application/json")
                .add("User-Agent", USER_AGENT);
        if (withJson) {
            builder.add("Content-Type", "application/json");
        }
        return builder.build();
    }
    
    private String handleResponse(Response response) throws ApiException, HttpException {
        int statusCode = response.code();
        String body;
        
        try {
            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new HttpException("Empty response body", statusCode);
            }
            body = responseBody.string();
        } catch (IOException e) {
            throw new HttpException("Failed to read response body: " + e.getMessage(), statusCode, e);
        }
        
        if (statusCode == 404 && apiErrorMessage(parseErrorBody(body)) == null) {
            throw new HttpException(
                "API endpoint not found (404). Check your base URL. Requested: " + response.request().url(),
                statusCode
            );
        }

        return switch (statusCode) {
            case 200, 201, 202 -> parseAndReturnData(body, response.request().url());
            default -> handleErrorResponse(body, statusCode, response.request().url());
        };
    }
    
    private String parseAndReturnData(String body, HttpUrl url) throws HttpException {
        try {
            objectMapper.readTree(body);
            return body;
        } catch (IOException e) {
            String truncatedBody = body.length() > 500 ? body.substring(0, 500) + "..." : body;
            throw new HttpException(
                "Failed to decode JSON response: " + e.getMessage() +
                ". Response body: " + truncatedBody + ". URL: " + url,
                0
            );
        }
    }
    
    private String handleErrorResponse(String body, int statusCode, HttpUrl url)
            throws ApiException, HttpException {
        Map<String, Object> data;
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(body, Map.class);
            data = parsed;
        } catch (IOException e) {
            String truncatedBody = body.length() > 500 ? body.substring(0, 500) + "..." : body;
            throw new HttpException(
                "Failed to decode JSON response: " + e.getMessage() +
                ". Response body: " + truncatedBody + ". URL: " + url,
                statusCode
            );
        }
        
        String apiMessage = apiErrorMessage(data);
        String errorMessage = apiMessage == null ? "Unknown API error" : apiMessage;
        String details = data.get("details") == null ? "" : String.valueOf(data.get("details"));
        String fullError = errorMessage + (details.isEmpty() ? "" : " - " + details);
        
        throw new ApiException(
            "API request failed to " + url,
            statusCode,
            fullError
        );
    }

    private Map<String, Object> parseErrorBody(String body) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(body, Map.class);
            return parsed;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Reads the message of an error body. Most errors are {"error": "..."}; request-validation
     * errors and unknown routes on the organization API are {"message": "..."}; a failed lane
     * creation has both, an error code and a message.
     */
    static String apiErrorMessage(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        String error = data.get("error") instanceof String e && !e.isEmpty() ? e : null;
        String message = data.get("message") instanceof String m && !m.isEmpty() ? m : null;
        if (error != null && message != null && !error.equals(message)) {
            return error + ": " + message;
        }
        return error != null ? error : message;
    }
}
