package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SMTP credentials of a new relay lane. {@code useTls} true: implicit TLS (usually port 465);
 * false or null (the default): STARTTLS when offered (usually port 587).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateRelayLane(
    @JsonProperty("hostname") String hostname,
    @JsonProperty("username") String username,
    @JsonProperty("password") String password,
    @JsonProperty("port") int port,
    @JsonProperty("use_tls") Boolean useTls
) {
}
