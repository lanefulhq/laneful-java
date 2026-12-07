package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Emails sent over the whole range.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailUsageTotal(
    @JsonProperty("sent") long sent
) {
}
