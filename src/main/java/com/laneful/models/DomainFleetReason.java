package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Evidence behind a domain's health bands. {@code source} is outlook_snds, postmaster_spam,
 * event_spam, soft_bounce_warning, bounce_critical, hard_bounce, dmarc_auth or dmarc_policy;
 * {@code band} is critical, watch, healthy or nodata.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DomainFleetReason(
    @JsonProperty("source") String source,
    @JsonProperty("band") String band,
    @JsonProperty("day") String day,
    @JsonProperty("value") String value,
    @JsonProperty("detail") String detail,
    @JsonProperty("metric") String metric
) {
}
