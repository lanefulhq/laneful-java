package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A workspace's webhooks.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListWebhooksResponse(
    @JsonProperty("webhooks") List<WebhookConfig> webhooks
) {
    public ListWebhooksResponse {
        if (webhooks == null) {
            webhooks = List.of();
        }
    }
}
