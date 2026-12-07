package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A workspace API key, used to send email for that workspace. Email sent with it goes through
 * {@code trackId} (a domain's emailTrackId overrides it); empty {@code allowedIps} allows any IP;
 * {@code key} is the secret, returned only by createApiKey.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiKey(
    @JsonProperty("api_key_id") String apiKeyId,
    @JsonProperty("workspace_id") long workspaceId,
    @JsonProperty("name") String name,
    @JsonProperty("track_id") String trackId,
    @JsonProperty("allowed_ips") List<String> allowedIps,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("key") String key
) {
    public ApiKey {
        if (allowedIps == null) {
            allowedIps = List.of();
        }
    }
}
