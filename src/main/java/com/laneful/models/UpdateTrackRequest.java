package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Changes to a track; null fields are unchanged and {@code tags} replaces the tags.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateTrackRequest(
    @JsonProperty("title") String title,
    @JsonProperty("add_lane_ids") List<String> addLaneIds,
    @JsonProperty("remove_lane_ids") List<String> removeLaneIds,
    @JsonProperty("tags") List<String> tags
) {
}
