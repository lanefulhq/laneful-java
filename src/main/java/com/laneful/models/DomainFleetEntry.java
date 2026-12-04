package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Deliverability health of one sending domain over the radar's window. {@code health} is the
 * worst band reached; {@code dailyBands} has one band per day, oldest first; {@code workspaceId} is
 * null when the domain isn't in a workspace; {@code lowVolume} means fewer than 100 messages a day.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DomainFleetEntry(
    @JsonProperty("domain") String domain,
    @JsonProperty("workspace_id") Long workspaceId,
    @JsonProperty("volume") long volume,
    @JsonProperty("health") String health,
    @JsonProperty("daily_bands") List<String> dailyBands,
    @JsonProperty("reasons") List<DomainFleetReason> reasons,
    @JsonProperty("low_volume") boolean lowVolume,
    @JsonProperty("first_in_band_at") String firstInBandAt,
    @JsonProperty("computed_at") String computedAt
) {
    public DomainFleetEntry {
        if (dailyBands == null) {
            dailyBands = List.of();
        }
        if (reasons == null) {
            reasons = List.of();
        }
    }
}
