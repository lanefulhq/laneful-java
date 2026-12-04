package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * An unsubscribed address and the groups it unsubscribed from.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Unsubscribe(
    @JsonProperty("email") String email,
    @JsonProperty("unsubscribe_groups") List<UnsubscribeGroup> unsubscribeGroups,
    @JsonProperty("created_at") long createdAt
) {
    public Unsubscribe {
        if (unsubscribeGroups == null) {
            unsubscribeGroups = List.of();
        }
    }
}
