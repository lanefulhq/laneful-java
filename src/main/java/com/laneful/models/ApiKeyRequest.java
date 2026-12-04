package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Creates an API key (name and trackId required) or changes one: on update null fields are
 * unchanged and an empty {@code allowedIps} allows any IP.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiKeyRequest(
    @JsonProperty("name") String name,
    @JsonProperty("track_id") String trackId,
    @JsonProperty("allowed_ips") List<String> allowedIps
) {
}
