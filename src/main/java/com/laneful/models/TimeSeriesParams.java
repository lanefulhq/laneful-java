package com.laneful.models;

import java.util.List;
import java.util.Map;

/**
 * Filters for getEmailUsage and getEmailStats. Null values use the defaults: all workspaces, from
 * the first day of the current UTC month through today, per day. Dates are YYYY-MM-DD; granularity
 * is "day" or "month". The range can span at most 90 days per day and 365 per month, and
 * workspaceIds accepts at most 100 IDs.
 */
public record TimeSeriesParams(
    List<Long> workspaceIds,
    String startDate,
    String endDate,
    String granularity
) {
    public List<Map.Entry<String, String>> toQuery() {
        return new QueryBuilder()
            .workspaceIds(workspaceIds)
            .add("start_date", startDate)
            .add("end_date", endDate)
            .add("granularity", granularity)
            .build();
    }
}
