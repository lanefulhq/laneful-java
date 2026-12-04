package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Pagination of a listing; {@code nextCursor} is null when there are no more results.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Pagination(
    @JsonProperty("next_cursor") String nextCursor
) {
}
