package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for listing lanes: type is "ip" or "relay" (limit max 100).
 */
public record ListLanesParams(String type, String cursor, Integer limit) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .add("type", type)
            .page(cursor, limit)
            .build();
    }
}
