package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Email event counts of one day or month, or of the whole range ({@code startDate} and
 * {@code endDate} are null on totals). Events are counted on the UTC day they happened, so
 * {@code delivered} can exceed {@code sent}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailStatsCounts(
    @JsonProperty("start_date") String startDate,
    @JsonProperty("end_date") String endDate,
    @JsonProperty("sent") long sent,
    @JsonProperty("delivered") long delivered,
    @JsonProperty("hard_bounces") long hardBounces,
    @JsonProperty("soft_bounces") long softBounces,
    @JsonProperty("drops") long drops,
    @JsonProperty("spam_complaints") long spamComplaints,
    @JsonProperty("unsubscribes") long unsubscribes,
    @JsonProperty("opens") long opens,
    @JsonProperty("clicks") long clicks
) {
}
