package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A bounce or spam complaint recorded for an address. {@code code} is the SMTP code or
 * "spam-complaint"; only hard bounces suppress sends; {@code deliverabilityIssue} is true when the
 * sending side (reputation, authentication or content) caused it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Bounce(
    @JsonProperty("email") String email,
    @JsonProperty("code") String code,
    @JsonProperty("extended_code") String extendedCode,
    @JsonProperty("text") String text,
    @JsonProperty("is_hard") boolean isHard,
    @JsonProperty("deliverability_issue") boolean deliverabilityIssue,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("profile_id") Long profileId
) {
}
