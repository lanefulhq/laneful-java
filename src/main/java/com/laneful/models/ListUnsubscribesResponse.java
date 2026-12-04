package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of unsubscribes.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListUnsubscribesResponse(
    @JsonProperty("unsubscribes") List<Unsubscribe> unsubscribes,
    @JsonProperty("next_cursor") String nextCursor
) {
    public ListUnsubscribesResponse {
        if (unsubscribes == null) {
            unsubscribes = List.of();
        }
    }
}
