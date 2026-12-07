package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of workspaces.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListWorkspacesResponse(
    @JsonProperty("workspaces") List<Workspace> workspaces,
    @JsonProperty("pagination") Pagination pagination
) {
    public ListWorkspacesResponse {
        if (workspaces == null) {
            workspaces = List.of();
        }
    }

    /** The cursor of the next page, or null when there are no more results. */
    @JsonIgnore
    public String nextCursor() {
        return pagination == null ? null : pagination.nextCursor();
    }
}
