package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for listing bounces (limit: default 50, max 1000).
 */
public record ListBouncesParams(String cursor, Integer limit, String email) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .page(cursor, limit)
            .add("email", email)
            .build();
    }
}
