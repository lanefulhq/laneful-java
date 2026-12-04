package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paginated list of Google Postmaster compliance reports.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ListGooglePostmasterComplianceReportsResponse(
    @JsonProperty("compliance_reports") List<GooglePostmasterComplianceReport> complianceReports,
    @JsonProperty("next_cursor") String nextCursor
) {
    public ListGooglePostmasterComplianceReportsResponse {
        if (complianceReports == null) {
            complianceReports = List.of();
        }
    }
}
