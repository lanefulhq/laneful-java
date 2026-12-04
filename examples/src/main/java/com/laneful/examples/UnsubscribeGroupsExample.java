package com.laneful.examples;

import com.laneful.client.LanefulOrgClient;
import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.ListUnsubscribeGroupsParams;
import com.laneful.models.UnsubscribeGroup;

public class UnsubscribeGroupsExample {
    public static void main(String[] args) {
        String baseUrl = envOr("LANEFUL_ORG_BASE_URL", LanefulOrgClient.DEFAULT_BASE_URL);
        String authToken = System.getenv("LANEFUL_ORG_AUTH_TOKEN");
        long workspaceId = Long.parseLong(envOr("LANEFUL_WORKSPACE_ID", "1"));

        if (authToken == null) {
            System.err.println("Missing LANEFUL_ORG_AUTH_TOKEN");
            System.exit(1);
        }

        try {
            LanefulOrgClient org = new LanefulOrgClient(authToken, java.time.Duration.ofSeconds(30), null, baseUrl);

            UnsubscribeGroup created = org.createUnsubscribeGroup(workspaceId, "Newsletters");
            System.out.println("Created group " + created.unsubscribeGroupId() + ": " + created.name());

            UnsubscribeGroup updated = org.updateUnsubscribeGroup(
                workspaceId,
                created.unsubscribeGroupId(),
                "Weekly Newsletters"
            );
            System.out.println("Updated name: " + updated.name());

            var list = org.listUnsubscribeGroups(workspaceId, new ListUnsubscribeGroupsParams(null, 50, null));
            for (UnsubscribeGroup group : list.unsubscribeGroups()) {
                System.out.println("- " + group.unsubscribeGroupId() + " " + group.name());
            }
        } catch (ValidationException | ApiException | HttpException e) {
            System.err.println("Unsubscribe group API error: " + e.getMessage());
        }
    }

    private static String envOr(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? fallback : value;
    }

}
