package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A single track.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TrackResponse(
    @JsonProperty("track") Track track
) {
}
