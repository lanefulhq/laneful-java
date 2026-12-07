package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A single webhook.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WebhookConfigResponse(
    @JsonProperty("webhook") WebhookConfig webhook
) {
}
