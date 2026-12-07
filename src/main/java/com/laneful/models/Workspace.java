package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A workspace of the organization.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Workspace(
    @JsonProperty("workspace_id") long workspaceId,
    @JsonProperty("name") String name
) {
}
