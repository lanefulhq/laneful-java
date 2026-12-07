package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Request body for creating a track (type defaults to "email").
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateTrackRequest(
    @JsonProperty("title") String title,
    @JsonProperty("tags") List<String> tags,
    @JsonProperty("lane_ids") List<String> laneIds
) {
}
