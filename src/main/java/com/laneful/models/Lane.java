package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A sending path: a dedicated IP ({@code ipLane}) or an SMTP relay ({@code relayLane}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Lane(
    @JsonProperty("lane_id") String laneId,
    @JsonProperty("organization_id") long organizationId,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("title") String title,
    @JsonProperty("ip_lane") IpLane ipLane,
    @JsonProperty("relay_lane") RelayLane relayLane
) {
}
