package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A webhook endpoint of a workspace, managed with the Organization API. {@code transformationType}
 * is laneful, mailgun or sendgrid; an empty {@code eventTypes} subscribes to all events.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WebhookConfig(
    @JsonProperty("webhook_id") long webhookId,
    @JsonProperty("workspace_id") long workspaceId,
    @JsonProperty("webhook_url") String webhookUrl,
    @JsonProperty("event_types") List<String> eventTypes,
    @JsonProperty("batch_mode") boolean batchMode,
    @JsonProperty("transformation_type") String transformationType,
    @JsonProperty("created_at") long createdAt
) {
    public WebhookConfig {
        if (eventTypes == null) {
            eventTypes = List.of();
        }
    }
}
