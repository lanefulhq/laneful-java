package com.laneful.client;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.ApiKeyRequest;
import com.laneful.models.ApiKeyResponse;
import com.laneful.models.CreateDomainRequest;
import com.laneful.models.CreateLaneRequest;
import com.laneful.models.CreateLaneResponse;
import com.laneful.models.CreateTrackRequest;
import com.laneful.models.CreateWebhookResponse;
import com.laneful.models.Domain;
import com.laneful.models.Email;
import com.laneful.models.EmailStats;
import com.laneful.models.EmailUsage;
import com.laneful.models.GooglePostmasterParams;
import com.laneful.models.Lane;
import com.laneful.models.ListApiKeysResponse;
import com.laneful.models.ListBouncesParams;
import com.laneful.models.ListBouncesResponse;
import com.laneful.models.ListDomainFleetRadarParams;
import com.laneful.models.ListDomainFleetRadarResponse;
import com.laneful.models.ListDomainSpamRatioRadarParams;
import com.laneful.models.ListDomainSpamRatioRadarResponse;
import com.laneful.models.ListDomainsParams;
import com.laneful.models.ListDomainsResponse;
import com.laneful.models.ListGooglePostmasterComplianceReportsResponse;
import com.laneful.models.ListGooglePostmasterDomainStatsResponse;
import com.laneful.models.ListGooglePostmasterSpamReportsParams;
import com.laneful.models.ListGooglePostmasterSpamReportsResponse;
import com.laneful.models.ListLanesParams;
import com.laneful.models.ListLanesResponse;
import com.laneful.models.ListSndsReportsParams;
import com.laneful.models.ListSndsReportsResponse;
import com.laneful.models.ListTracksResponse;
import com.laneful.models.ListUnsubscribeGroupsParams;
import com.laneful.models.ListUnsubscribeGroupsResponse;
import com.laneful.models.ListUnsubscribesParams;
import com.laneful.models.ListUnsubscribesResponse;
import com.laneful.models.ListWebhooksResponse;
import com.laneful.models.ListWorkspacesParams;
import com.laneful.models.ListWorkspacesResponse;
import com.laneful.models.MailSettings;
import com.laneful.models.PageParams;
import com.laneful.models.QueueDepth;
import com.laneful.models.SuccessResponse;
import com.laneful.models.TimeSeriesParams;
import com.laneful.models.TrackResponse;
import com.laneful.models.UnsubscribeGroup;
import com.laneful.models.UnsubscribeGroupResponse;
import com.laneful.models.UpdateDomainRequest;
import com.laneful.models.UpdateTrackRequest;
import com.laneful.models.WebhookConfigRequest;
import com.laneful.models.WebhookConfigResponse;
import com.laneful.models.WebhookSecretResponse;
import com.laneful.models.Workspace;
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
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Main client for communicating with the Laneful API.
 * Email sending uses a send host (https://your-endpoint.send.laneful.net).
 * Domain, unsubscribe-group, and analytics endpoints use the organization
 * API host (https://api.laneful.net).
 */
public class LanefulClient {
    
    private static final String API_VERSION = "v1";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final String USER_AGENT = "laneful-java/1.4.0";
    
    private final String baseUrl;
    private final String authToken;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    /**
     * Creates a new LanefulClient with the specified configuration.
     */
    public LanefulClient(String baseUrl, String authToken) throws ValidationException {
        this(baseUrl, authToken, DEFAULT_TIMEOUT);
    }
    
    /**
     * Creates a new LanefulClient with custom timeout.
     */
    public LanefulClient(String baseUrl, String authToken, Duration timeout) throws ValidationException {
        this(baseUrl, authToken, timeout, null);
    }
    
    /**
     * Creates a new LanefulClient with custom HTTP client.
     */
    public LanefulClient(String baseUrl, String authToken, Duration timeout, OkHttpClient httpClient) throws ValidationException {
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
     * Sends a single email.
     */
    public Map<String, Object> sendEmail(Email email) throws ApiException, HttpException, ValidationException {
        return sendEmails(Arrays.asList(email), null);
    }

    /**
     * Sends a single email with request-level mail settings.
     */
    public Map<String, Object> sendEmail(Email email, MailSettings settings)
            throws ApiException, HttpException, ValidationException {
        return sendEmails(Arrays.asList(email), settings);
    }
    
    /**
     * Sends multiple emails.
     */
    public Map<String, Object> sendEmails(List<Email> emails) throws ApiException, HttpException, ValidationException {
        return sendEmails(emails, null);
    }

    /**
     * Sends multiple emails with request-level mail settings.
     */
    public Map<String, Object> sendEmails(List<Email> emails, MailSettings settings)
            throws ApiException, HttpException, ValidationException {
        if (emails == null || emails.isEmpty()) {
            throw new ValidationException("Emails list cannot be empty");
        }
        
        for (Email email : emails) {
            if (email == null) {
                throw new ValidationException("Email cannot be null");
            }
        }

        Map<String, Object> requestData = new LinkedHashMap<>();
        requestData.put("emails", emails);
        if (settings != null) {
            requestData.put("mail_settings", settings);
        }

        return request("POST", "/email/send", requestData, null);
    }

    /**
     * List unsubscribe groups for a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListUnsubscribeGroupsResponse listUnsubscribeGroups(long workspaceId, ListUnsubscribeGroupsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/unsubscribe-groups",
            null,
            params == null ? null : params.toQuery(),
            ListUnsubscribeGroupsResponse.class
        );
    }

    /**
     * Create an unsubscribe group in a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public UnsubscribeGroup createUnsubscribeGroup(long workspaceId, String name)
            throws ApiException, HttpException {
        UnsubscribeGroupResponse response = request(
            "POST",
            "/workspaces/" + workspaceId + "/unsubscribe-groups",
            Map.of("name", name),
            null,
            UnsubscribeGroupResponse.class
        );
        return response.unsubscribeGroup();
    }

    /**
     * Update an unsubscribe group.
     * Uses the organization API host (https://api.laneful.net).
     */
    public UnsubscribeGroup updateUnsubscribeGroup(long workspaceId, long unsubscribeGroupId, String name)
            throws ApiException, HttpException {
        UnsubscribeGroupResponse response = request(
            "PATCH",
            "/workspaces/" + workspaceId + "/unsubscribe-groups/" + unsubscribeGroupId,
            Map.of("name", name),
            null,
            UnsubscribeGroupResponse.class
        );
        return response.unsubscribeGroup();
    }

    /**
     * List sending domains for a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListDomainsResponse listDomains(long workspaceId, ListDomainsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/domains",
            null,
            params == null ? null : params.toQuery(),
            ListDomainsResponse.class
        );
    }

    /**
     * Get a single sending domain by name.
     * Uses the organization API host (https://api.laneful.net).
     */
    public Domain getDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            null,
            null,
            Domain.class
        );
    }

    /**
     * Create a sending domain in a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public Domain createDomain(long workspaceId, CreateDomainRequest createRequest)
            throws ApiException, HttpException {
        return request("POST", "/workspaces/" + workspaceId + "/domains", createRequest, null, Domain.class);
    }

    /**
     * Update a domain's mutable settings (currently the email track).
     * Uses the organization API host (https://api.laneful.net).
     */
    public Domain updateDomain(long workspaceId, String domain, UpdateDomainRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            updateRequest,
            null,
            Domain.class
        );
    }

    /**
     * Trigger DNS verification for a domain. Each of the returned domain's dnsRecords carries a
     * status. Once the domain is verified and its tracking CNAME points to Laneful, this also
     * issues the tracking hostname's HTTPS certificate; if that fails the domain stays verified and
     * an ApiException is thrown with status 400 (e.g. a CAA record blocks letsencrypt.org), 429
     * (rate limited) or 503 (not issued yet). Verify again to retry.
     * Uses the organization API host (https://api.laneful.net).
     */
    public Domain verifyDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain) + "/verify",
            null,
            null,
            Domain.class
        );
    }

    /**
     * Delete a sending domain from a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List domains whose spam complaint ratio reached a critical level.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListDomainSpamRatioRadarResponse listDomainSpamRatioRadar(ListDomainSpamRatioRadarParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/radar/domain-spam-ratio",
            null,
            params == null ? null : params.toQuery(),
            ListDomainSpamRatioRadarResponse.class
        );
    }

    /**
     * List daily Google Postmaster Tools spam-rate reports.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListGooglePostmasterSpamReportsResponse listGooglePostmasterSpamReports(
            ListGooglePostmasterSpamReportsParams params
    ) throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/google-postmaster/spam-reports",
            null,
            params == null ? null : params.toQuery(),
            ListGooglePostmasterSpamReportsResponse.class
        );
    }

    /**
     * List daily Microsoft SNDS reports for the organization's sending IPs.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListSndsReportsResponse listSndsReports(ListSndsReportsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/microsoft-snds/reports",
            null,
            params == null ? null : params.toQuery(),
            ListSndsReportsResponse.class
        );
    }

    /**
     * List the organization's workspaces.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListWorkspacesResponse listWorkspaces(ListWorkspacesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces", null, query(params == null ? null : params.toQuery()),
            ListWorkspacesResponse.class
        );
    }

    /**
     * Create a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public Workspace createWorkspace(String name)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces",
            Map.of("name", name),
            null,
            Workspace.class
        );
    }

    /**
     * Rename a workspace.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse updateWorkspace(long workspaceId, String name)
            throws ApiException, HttpException {
        return request(
            "PUT",
            "/workspaces",
            Map.of("workspace_id", workspaceId, "name", name),
            null,
            SuccessResponse.class
        );
    }

    /**
     * Delete a workspace. Its API keys, domains and webhooks are deleted immediately; its remaining
     * data (bounces, unsubscribes, groups, templates, logs, settings) 30 days later.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteWorkspace(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId,
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List the organization's lanes.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListLanesResponse listLanes(ListLanesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/lanes", null, query(params == null ? null : params.toQuery()),
            ListLanesResponse.class
        );
    }

    /**
     * Create an IP lane ({@link CreateLaneRequest#ipLane}) or a relay lane ({@link CreateLaneRequest#relayLane}).
     * Uses the organization API host (https://api.laneful.net).
     */
    public CreateLaneResponse createLane(CreateLaneRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/lanes",
            createRequest,
            null,
            CreateLaneResponse.class
        );
    }

    /**
     * Get a lane.
     * Uses the organization API host (https://api.laneful.net).
     */
    public Lane getLane(String laneId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/lanes/" + encodePath(laneId),
            null,
            null,
            Lane.class
        );
    }

    /**
     * Delete a lane. Fails with 400 while the lane is in use.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteLane(String laneId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/lanes/" + encodePath(laneId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List the organization's tracks (limit: default 50, max 100).
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListTracksResponse listTracks(PageParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/tracks", null, query(params == null ? null : params.toQuery()),
            ListTracksResponse.class
        );
    }

    /**
     * Create a track, optionally with lanes.
     * Uses the organization API host (https://api.laneful.net).
     */
    public TrackResponse createTrack(CreateTrackRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/tracks",
            createRequest,
            null,
            TrackResponse.class
        );
    }

    /**
     * Get a track.
     * Uses the organization API host (https://api.laneful.net).
     */
    public TrackResponse getTrack(String trackId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/tracks/" + encodePath(trackId),
            null,
            null,
            TrackResponse.class
        );
    }

    /**
     * Rename a track, add or remove lanes, or replace its tags.
     * Uses the organization API host (https://api.laneful.net).
     */
    public TrackResponse updateTrack(String trackId, UpdateTrackRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/tracks/" + encodePath(trackId),
            updateRequest,
            null,
            TrackResponse.class
        );
    }

    /**
     * Delete a track. Fails with 400 while the track is in use.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteTrack(String trackId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/tracks/" + encodePath(trackId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a track's lanes.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListLanesResponse listTrackLanes(String trackId, PageParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/tracks/" + encodePath(trackId) + "/lanes", null, query(params == null ? null : params.toQuery()),
            ListLanesResponse.class
        );
    }

    /**
     * How many emails the organization sent, per UTC day or month. An email counts as sent when
     * Laneful accepts the send request.
     * Uses the organization API host (https://api.laneful.net).
     */
    public EmailUsage getEmailUsage(TimeSeriesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/usage/emails", null, query(params == null ? null : params.toQuery()),
            EmailUsage.class
        );
    }

    /**
     * Deliveries, bounces, drops, spam complaints, unsubscribes, opens and clicks of the
     * organization's email, per UTC day or month.
     * Uses the organization API host (https://api.laneful.net).
     */
    public EmailStats getEmailStats(TimeSeriesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/stats/emails", null, query(params == null ? null : params.toQuery()),
            EmailStats.class
        );
    }

    /**
     * List a workspace's webhooks.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListWebhooksResponse listWebhooks(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks",
            null,
            null,
            ListWebhooksResponse.class
        );
    }

    /**
     * Create a webhook (at most 5 per workspace) and return it with its signing secret.
     * Uses the organization API host (https://api.laneful.net).
     */
    public CreateWebhookResponse createWebhook(long workspaceId, WebhookConfigRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/webhooks",
            createRequest,
            null,
            CreateWebhookResponse.class
        );
    }

    /**
     * Get a webhook.
     * Uses the organization API host (https://api.laneful.net).
     */
    public WebhookConfigResponse getWebhook(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            null,
            null,
            WebhookConfigResponse.class
        );
    }

    /**
     * Replace a webhook's configuration; null batchMode and transformationType reset to false and
     * "laneful".
     * Uses the organization API host (https://api.laneful.net).
     */
    public WebhookConfigResponse updateWebhook(long workspaceId, long webhookId, WebhookConfigRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            updateRequest,
            null,
            WebhookConfigResponse.class
        );
    }

    /**
     * Delete a webhook.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteWebhook(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * Read a webhook's signing secret. Read Only organization keys can't call this.
     * Uses the organization API host (https://api.laneful.net).
     */
    public WebhookSecretResponse getWebhookSecret(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId + "/secret",
            null,
            null,
            WebhookSecretResponse.class
        );
    }

    /**
     * List a workspace's bounces.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListBouncesResponse listBounces(long workspaceId, ListBouncesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces/" + workspaceId + "/bounces", null, query(params == null ? null : params.toQuery()),
            ListBouncesResponse.class
        );
    }

    /**
     * Remove addresses from a workspace's bounce list, so email is sent to them again.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteBounces(long workspaceId, List<String> emails)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/bounces",
            Map.of("emails", emails),
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a workspace's unsubscribes.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListUnsubscribesResponse listUnsubscribes(long workspaceId, ListUnsubscribesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces/" + workspaceId + "/unsubscribes", null, query(params == null ? null : params.toQuery()),
            ListUnsubscribesResponse.class
        );
    }

    /**
     * Remove addresses from a workspace's unsubscribe list.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteUnsubscribes(long workspaceId, List<String> emails)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/unsubscribes",
            Map.of("emails", emails),
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a workspace's API keys (without their secrets).
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListApiKeysResponse listApiKeys(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/api_keys",
            null,
            null,
            ListApiKeysResponse.class
        );
    }

    /**
     * Create an API key. The returned key is the only time the secret is returned.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ApiKeyResponse createApiKey(long workspaceId, ApiKeyRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/api_keys",
            createRequest,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Get an API key (without its secret).
     * Uses the organization API host (https://api.laneful.net).
     */
    public ApiKeyResponse getApiKey(long workspaceId, String apiKeyId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            null,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Change an API key's name, track or allowed IPs.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ApiKeyResponse updateApiKey(long workspaceId, String apiKeyId, ApiKeyRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            updateRequest,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Delete an API key.
     * Uses the organization API host (https://api.laneful.net).
     */
    public SuccessResponse deleteApiKey(long workspaceId, String apiKeyId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * Deliverability health of every sending domain, with the evidence behind each assessment.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListDomainFleetRadarResponse listDomainFleetRadar(ListDomainFleetRadarParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/radar/domain-fleet", null, query(params == null ? null : params.toQuery()),
            ListDomainFleetRadarResponse.class
        );
    }

    /**
     * Mail queued for delivery per track and mailbox provider (enterprise only). Pass null for all
     * tracks.
     * Uses the organization API host (https://api.laneful.net).
     */
    public QueueDepth getQueueDepth(String trackId)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/queue-depth", null, trackId == null || trackId.isEmpty() ? null : List.of(Map.entry("track_id", trackId)),
            QueueDepth.class
        );
    }

    /**
     * Daily Google Postmaster Tools stats (spam, rejection, authentication and TLS rates).
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListGooglePostmasterDomainStatsResponse listGooglePostmasterDomainStats(GooglePostmasterParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/google-postmaster/domain-stats", null, query(params == null ? null : params.toQuery()),
            ListGooglePostmasterDomainStatsResponse.class
        );
    }

    /**
     * Google Postmaster Tools verdicts on the Gmail bulk-sender requirements.
     * Uses the organization API host (https://api.laneful.net).
     */
    public ListGooglePostmasterComplianceReportsResponse listGooglePostmasterComplianceReports(GooglePostmasterParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/google-postmaster/compliance-reports", null, query(params == null ? null : params.toQuery()),
            ListGooglePostmasterComplianceReportsResponse.class
        );
    }

    private static List<Map.Entry<String, String>> query(List<Map.Entry<String, String>> items) {
        return items == null || items.isEmpty() ? null : items;
    }

    private Map<String, Object> request(
            String method,
            String path,
            Object body,
            List<Map.Entry<String, String>> query
    ) throws ApiException, HttpException {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = request(method, path, body, query, Map.class);
        return data;
    }

    private <T> T request(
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

    private static String encodePath(String value) {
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
        
        return switch (statusCode) {
            case 404 -> throw new HttpException(
                "API endpoint not found (404). Check your base URL. Requested: " + response.request().url(),
                statusCode
            );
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
        
        String errorMessage = String.valueOf(data.getOrDefault("error", "Unknown API error"));
        String details = data.get("details") == null ? "" : String.valueOf(data.get("details"));
        String fullError = errorMessage + (details.isEmpty() ? "" : " - " + details);
        
        throw new ApiException(
            "API request failed to " + url,
            statusCode,
            fullError
        );
    }
}
