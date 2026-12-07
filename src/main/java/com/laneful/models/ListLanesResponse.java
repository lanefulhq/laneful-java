package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of lanes.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListLanesResponse(
    @JsonProperty("lanes") List<Lane> lanes,
    @JsonProperty("pagination") Pagination pagination
) {
    public ListLanesResponse {
        if (lanes == null) {
            lanes = List.of();
        }
    }

    /** The cursor of the next page, or null when there are no more results. */
    @JsonIgnore
    public String nextCursor() {
        return pagination == null ? null : pagination.nextCursor();
    }
}
