package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A workspace's API keys.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListApiKeysResponse(
    @JsonProperty("api_keys") List<ApiKey> apiKeys
) {
    public ListApiKeysResponse {
        if (apiKeys == null) {
            apiKeys = List.of();
        }
    }
}
