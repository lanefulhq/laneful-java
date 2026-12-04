package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Creates or replaces a webhook. {@code webhookUrl} must use https:// and be publicly reachable;
 * {@code eventTypes} may hold request, delivery, open, click, drop, spam_complaint, unsubscribe and
 * bounce (empty subscribes to all). updateWebhook replaces the whole configuration: null
 * {@code batchMode} and {@code transformationType} reset to false and "laneful".
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WebhookConfigRequest(
    @JsonProperty("webhook_url") String webhookUrl,
    @JsonProperty("event_types") List<String> eventTypes,
    @JsonProperty("batch_mode") Boolean batchMode,
    @JsonProperty("transformation_type") String transformationType
) {
}
