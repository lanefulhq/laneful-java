package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Query parameters for Google Postmaster domain stats and compliance reports. latestOnly
 * (compliance reports only) returns each domain's reports on its latest date, its current state.
 */
public record GooglePostmasterParams(
    List<Long> workspaceIds,
    String domain,
    String startDate,
    String endDate,
    String cursor,
    Integer limit,
    boolean latestOnly
) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .workspaceIds(workspaceIds)
            .add("domain", domain)
            .add("start_date", startDate)
            .add("end_date", endDate)
            .page(cursor, limit)
            .add("latest_only", latestOnly ? "true" : null)
            .build();
    }
}
