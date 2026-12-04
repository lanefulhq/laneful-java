package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for listing unsubscribes (limit: default 50, max 1000).
 */
public record ListUnsubscribesParams(String cursor, Integer limit, Long unsubscribeGroupId) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .page(cursor, limit)
            .add("unsubscribe_group_id", unsubscribeGroupId)
            .build();
    }
}
