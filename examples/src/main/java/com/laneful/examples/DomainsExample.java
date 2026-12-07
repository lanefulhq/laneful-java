package com.laneful.examples;

import com.laneful.client.LanefulOrgClient;
import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.CreateDomainRequest;
import com.laneful.models.Domain;
import com.laneful.models.ListDomainsParams;
import com.laneful.models.UpdateDomainRequest;

public class DomainsExample {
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

            var list = org.listDomains(workspaceId, new ListDomainsParams(null, 50, null));
            System.out.println("Domains: " + list.domains().size());

            Domain domain = org.createDomain(workspaceId, new CreateDomainRequest(
                "mydomain.com",
                "tracking",
                "return-path"
            ));
            System.out.println("Created " + domain.domain() + ", verified=" + domain.verified());

            domain = org.verifyDomain(workspaceId, "mydomain.com");
            System.out.println("Verification: dmarc=" + domain.dmarcVerified());

            domain = org.updateDomain(
                workspaceId,
                "mydomain.com",
                new UpdateDomainRequest("e59f0a35-05bc-4516-b585-c06f69c3e67e")
            );
            System.out.println("Email track: " + domain.emailTrackId());
        } catch (ValidationException | ApiException | HttpException e) {
            System.err.println("Domain API error: " + e.getMessage());
        }
    }

    private static String envOr(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? fallback : value;
    }

}
