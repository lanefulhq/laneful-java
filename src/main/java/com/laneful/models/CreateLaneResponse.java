package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The ID of a new lane.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateLaneResponse(
    @JsonProperty("lane_id") String laneId
) {
}
