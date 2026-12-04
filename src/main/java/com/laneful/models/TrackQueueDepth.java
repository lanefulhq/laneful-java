package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Mail of one track queued for delivery; {@code isp} is keyed by mailbox provider.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TrackQueueDepth(
    @JsonProperty("total") long total,
    @JsonProperty("isp") Map<String, Long> isp
) {
    public TrackQueueDepth {
        if (isp == null) {
            isp = Map.of();
        }
    }
}
