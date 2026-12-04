package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Pagination parameters for listings that take only a cursor and a limit.
 */
public record PageParams(String cursor, Integer limit) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .page(cursor, limit)
            .build();
    }
}
