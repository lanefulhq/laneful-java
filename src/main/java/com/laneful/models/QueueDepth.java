package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Mail currently queued for delivery, keyed by track ID. {@code enabled} is false when queue depth
 * isn't enabled (enterprise only); {@code complete} is false when the counts are a lower bound.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record QueueDepth(
    @JsonProperty("enabled") boolean enabled,
    @JsonProperty("complete") boolean complete,
    @JsonProperty("tracks") Map<String, TrackQueueDepth> tracks
) {
    public QueueDepth {
        if (tracks == null) {
            tracks = Map.of();
        }
    }
}
