package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for listing workspaces (limit: default 50, max 1000).
 */
public record ListWorkspacesParams(String cursor, Integer limit, String filterName) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .page(cursor, limit)
            .add("filter[name]", filterName)
            .build();
    }
}
