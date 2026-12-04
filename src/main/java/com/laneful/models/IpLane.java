package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The IP of an IP lane, assigned by Laneful.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IpLane(
    @JsonProperty("ip") String ip
) {
}
