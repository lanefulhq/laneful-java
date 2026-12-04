package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Creates an IP lane ({@link #ipLane(String)}) or a relay lane ({@link #relayLane(String, CreateRelayLane)}).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateLaneRequest(
    @JsonProperty("title") String title,
    @JsonProperty("ip_lane") Map<String, Object> ipLane,
    @JsonProperty("relay_lane") CreateRelayLane relayLane
) {
    /** An IP lane; its IP is assigned automatically. */
    public static CreateLaneRequest ipLane(String title) {
        return new CreateLaneRequest(title, Map.of(), null);
    }

    /** A relay lane sending through the given SMTP server. */
    public static CreateLaneRequest relayLane(String title, CreateRelayLane relay) {
        return new CreateLaneRequest(title, null, relay);
    }
}
