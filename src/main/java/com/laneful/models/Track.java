package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * A group of lanes that email is sent through. {@code hourlyLimit} is the most emails the
 * track's IP lanes may send per hour.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Track(
    @JsonProperty("track_id") String trackId,
    @JsonProperty("title") String title,
    @JsonProperty("type") String type,
    @JsonProperty("tags") List<String> tags,
    @JsonProperty("hourly_limit") long hourlyLimit,
    @JsonProperty("created_at") long createdAt
) {
    public Track {
        if (tags == null) {
            tags = List.of();
        }
    }
}
