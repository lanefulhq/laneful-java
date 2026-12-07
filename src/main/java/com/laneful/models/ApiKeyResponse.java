package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A single API key.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiKeyResponse(
    @JsonProperty("api_key") ApiKey apiKey
) {
}
