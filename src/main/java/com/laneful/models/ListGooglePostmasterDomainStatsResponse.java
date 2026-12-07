package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of Google Postmaster domain stats.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListGooglePostmasterDomainStatsResponse(
    @JsonProperty("domain_stats") List<GooglePostmasterDomainStats> domainStats,
    @JsonProperty("next_cursor") String nextCursor
) {
    public ListGooglePostmasterDomainStatsResponse {
        if (domainStats == null) {
            domainStats = List.of();
        }
    }
}
