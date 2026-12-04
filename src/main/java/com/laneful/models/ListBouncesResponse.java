package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of bounces.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListBouncesResponse(
    @JsonProperty("bounces") List<Bounce> bounces,
    @JsonProperty("next_cursor") String nextCursor
) {
    public ListBouncesResponse {
        if (bounces == null) {
            bounces = List.of();
        }
    }
}
