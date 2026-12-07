package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Emails sent in one day or month (clipped to the requested range).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailUsageEntry(
    @JsonProperty("start_date") String startDate,
    @JsonProperty("end_date") String endDate,
    @JsonProperty("sent") long sent
) {
}
