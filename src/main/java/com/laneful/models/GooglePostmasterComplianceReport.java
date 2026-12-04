package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Google's verdict on one Gmail bulk-sender requirement for a domain, as named by Google
 * (e.g. DMARC_POLICY, COMPLIANT); the overall verdict is the DELIVERABILITY_STATUS requirement.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GooglePostmasterComplianceReport(
    @JsonProperty("workspace_id") long workspaceId,
    @JsonProperty("domain") String domain,
    @JsonProperty("date") String date,
    @JsonProperty("requirement") String requirement,
    @JsonProperty("status") String status,
    @JsonProperty("reason") String reason
) {
}
