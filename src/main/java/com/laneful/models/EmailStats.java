package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Email events over a range; {@code stats} has one entry per day or month, oldest first.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailStats(
    @JsonProperty("start_date") String startDate,
    @JsonProperty("end_date") String endDate,
    @JsonProperty("granularity") String granularity,
    @JsonProperty("total") EmailStatsCounts total,
    @JsonProperty("stats") List<EmailStatsCounts> stats
) {
    public EmailStats {
        if (stats == null) {
            stats = List.of();
        }
    }
}
