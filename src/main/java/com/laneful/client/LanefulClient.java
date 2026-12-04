package com.laneful.client;

import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.Email;
import com.laneful.models.MailSettings;
import okhttp3.OkHttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for sending email.
 *
 * <p>Create it with your account's sending host (https://your-endpoint.send.laneful.net) and a
 * send_only or full_access API key. Workspaces, domains, lanes and the other organization
 * resources are on {@link LanefulOrgClient}.
 */
public class LanefulClient extends BaseClient {

    /**
     * Creates a sending client for your account's sending host
     * (https://your-endpoint.send.laneful.net) and a send_only or full_access API key.
     */
    public LanefulClient(String baseUrl, String authToken) throws ValidationException {
        this(baseUrl, authToken, DEFAULT_TIMEOUT);
    }

    /**
     * Creates a sending client with a custom timeout.
     */
    public LanefulClient(String baseUrl, String authToken, Duration timeout) throws ValidationException {
        this(baseUrl, authToken, timeout, null);
    }

    /**
     * Creates a sending client with a custom HTTP client.
     */
    public LanefulClient(String baseUrl, String authToken, Duration timeout, OkHttpClient httpClient)
            throws ValidationException {
        super(baseUrl, authToken, timeout, httpClient);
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
}
