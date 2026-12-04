package com.laneful.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds query string items, skipping unset values. Used by the params records.
 */
final class QueryBuilder {
    private final List<Map.Entry<String, String>> items = new ArrayList<>();

    QueryBuilder add(String key, Object value) {
        if (value != null && !value.toString().isEmpty()) {
            items.add(Map.entry(key, value.toString()));
        }
        return this;
    }

    QueryBuilder page(String cursor, Integer limit) {
        add("cursor", cursor);
        if (limit != null && limit > 0) {
            add("limit", limit);
        }
        return this;
    }

    QueryBuilder workspaceIds(List<Long> ids) {
        if (ids != null) {
            for (Long id : ids) {
                add("workspace_ids", id);
            }
        }
        return this;
    }

    List<Map.Entry<String, String>> build() {
        return items;
    }
}
