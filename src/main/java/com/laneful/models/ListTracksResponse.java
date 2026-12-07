package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of tracks.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListTracksResponse(
    @JsonProperty("tracks") List<Track> tracks,
    @JsonProperty("pagination") Pagination pagination
) {
    public ListTracksResponse {
        if (tracks == null) {
            tracks = List.of();
        }
    }

    /** The cursor of the next page, or null when there are no more results. */
    @JsonIgnore
    public String nextCursor() {
        return pagination == null ? null : pagination.nextCursor();
    }
}
