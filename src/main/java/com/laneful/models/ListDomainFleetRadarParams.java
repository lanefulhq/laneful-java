package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for the domain fleet radar (days: default 3, max 7; limit: default 50, max 200).
 */
public record ListDomainFleetRadarParams(Integer days, String cursor, Integer limit) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .add("days", days)
            .page(cursor, limit)
            .build();
    }
}
