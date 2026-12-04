package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Emails the organization sent over a range; {@code usage} has one entry per day or month,
 * oldest first, including empty ones.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailUsage(
    @JsonProperty("start_date") String startDate,
    @JsonProperty("end_date") String endDate,
    @JsonProperty("granularity") String granularity,
    @JsonProperty("total") EmailUsageTotal total,
    @JsonProperty("usage") List<EmailUsageEntry> usage
) {
    public EmailUsage {
        if (usage == null) {
            usage = List.of();
        }
    }
}
