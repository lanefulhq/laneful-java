package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A new webhook and its signing secret, which only createWebhook and getWebhookSecret return.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateWebhookResponse(
    @JsonProperty("webhook") WebhookConfig webhook,
    @JsonProperty("signing_secret") String signingSecret
) {
}
