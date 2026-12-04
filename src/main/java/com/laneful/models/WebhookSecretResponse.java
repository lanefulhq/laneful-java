package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A webhook's signing secret.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WebhookSecretResponse(
    @JsonProperty("signing_secret") String signingSecret
) {
}
