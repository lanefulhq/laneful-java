package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated domain fleet radar, worst band first, then highest volume first.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListDomainFleetRadarResponse(
    @JsonProperty("domains") List<DomainFleetEntry> domains,
    @JsonProperty("next_cursor") String nextCursor
) {
    public ListDomainFleetRadarResponse {
        if (domains == null) {
            domains = List.of();
        }
    }
}
