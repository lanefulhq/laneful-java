package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SMTP relay of a relay lane. The password is never returned.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RelayLane(
    @JsonProperty("hostname") String hostname,
    @JsonProperty("username") String username,
    @JsonProperty("port") int port,
    @JsonProperty("use_tls") boolean useTls
) {
}
