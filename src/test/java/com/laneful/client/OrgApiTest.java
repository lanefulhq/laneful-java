package com.laneful.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.laneful.exceptions.ApiException;
import com.laneful.models.*;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class OrgApiTest {

    interface Call {
        void run(LanefulOrgClient c) throws Exception;
    }

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private MockWebServer server;
    private LanefulOrgClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        client = new LanefulOrgClient("token", Duration.ofSeconds(5), new OkHttpClient(), server.url("/").toString());
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    private void respond(int status, String body) {
        server.enqueue(new MockResponse().setResponseCode(status).setBody(body).setHeader("Content-Type", "application/json"));
    }

    static Stream<Arguments> requests() {
        return Stream.of(
            Arguments.of("listWorkspaces", (Call) c -> c.listWorkspaces(new ListWorkspacesParams(null, 10, "prod")), "GET", "/v1/workspaces?limit=10&filter%5Bname%5D=prod", null),
            Arguments.of("createWorkspace", (Call) c -> c.createWorkspace("w"), "POST", "/v1/workspaces", "{\"name\":\"w\"}"),
            Arguments.of("updateWorkspace", (Call) c -> c.updateWorkspace(3, "w"), "PUT", "/v1/workspaces", "{\"workspace_id\":3,\"name\":\"w\"}"),
            Arguments.of("deleteWorkspace", (Call) c -> c.deleteWorkspace(3), "DELETE", "/v1/workspaces/3", null),
            Arguments.of("listLanes", (Call) c -> c.listLanes(new ListLanesParams("relay", null, null)), "GET", "/v1/lanes?type=relay", null),
            Arguments.of("createLane ip", (Call) c -> c.createLane(CreateLaneRequest.ipLane("t")), "POST", "/v1/lanes", "{\"title\":\"t\",\"ip_lane\":{}}"),
            Arguments.of("createLane relay", (Call) c -> c.createLane(CreateLaneRequest.relayLane("t", new CreateRelayLane("h", "u", "p", 465, true))), "POST", "/v1/lanes", "{\"title\":\"t\",\"relay_lane\":{\"hostname\":\"h\",\"username\":\"u\",\"password\":\"p\",\"port\":465,\"use_tls\":true}}"),
            Arguments.of("getLane", (Call) c -> c.getLane("l1"), "GET", "/v1/lanes/l1", null),
            Arguments.of("deleteLane", (Call) c -> c.deleteLane("l1"), "DELETE", "/v1/lanes/l1", null),
            Arguments.of("listTracks", (Call) c -> c.listTracks(new PageParams("c", null)), "GET", "/v1/tracks?cursor=c", null),
            Arguments.of("createTrack", (Call) c -> c.createTrack(new CreateTrackRequest("t", null, List.of("l1"))), "POST", "/v1/tracks", "{\"title\":\"t\",\"lane_ids\":[\"l1\"]}"),
            Arguments.of("getTrack", (Call) c -> c.getTrack("t1"), "GET", "/v1/tracks/t1", null),
            Arguments.of("updateTrack", (Call) c -> c.updateTrack("t1", new UpdateTrackRequest(null, List.of("l2"), null, List.of())), "PATCH", "/v1/tracks/t1", "{\"add_lane_ids\":[\"l2\"],\"tags\":[]}"),
            Arguments.of("deleteTrack", (Call) c -> c.deleteTrack("t1"), "DELETE", "/v1/tracks/t1", null),
            Arguments.of("listTrackLanes", (Call) c -> c.listTrackLanes("t1", new PageParams(null, 5)), "GET", "/v1/tracks/t1/lanes?limit=5", null),
            Arguments.of("getEmailUsage", (Call) c -> c.getEmailUsage(new TimeSeriesParams(List.of(1L, 2L), "2026-11-01", null, "month")), "GET", "/v1/usage/emails?workspace_ids=1&workspace_ids=2&start_date=2026-11-01&granularity=month", null),
            Arguments.of("getEmailStats", (Call) c -> c.getEmailStats(null), "GET", "/v1/stats/emails", null),
            Arguments.of("listWebhooks", (Call) c -> c.listWebhooks(1), "GET", "/v1/workspaces/1/webhooks", null),
            Arguments.of("createWebhook", (Call) c -> c.createWebhook(1, new WebhookConfigRequest("https://x", List.of(), null, null)), "POST", "/v1/workspaces/1/webhooks", "{\"webhook_url\":\"https://x\",\"event_types\":[]}"),
            Arguments.of("getWebhook", (Call) c -> c.getWebhook(1, 9), "GET", "/v1/workspaces/1/webhooks/9", null),
            Arguments.of("updateWebhook", (Call) c -> c.updateWebhook(1, 9, new WebhookConfigRequest("https://x", List.of("bounce"), true, "sendgrid")), "PATCH", "/v1/workspaces/1/webhooks/9", "{\"webhook_url\":\"https://x\",\"event_types\":[\"bounce\"],\"batch_mode\":true,\"transformation_type\":\"sendgrid\"}"),
            Arguments.of("deleteWebhook", (Call) c -> c.deleteWebhook(1, 9), "DELETE", "/v1/workspaces/1/webhooks/9", null),
            Arguments.of("getWebhookSecret", (Call) c -> c.getWebhookSecret(1, 9), "GET", "/v1/workspaces/1/webhooks/9/secret", null),
            Arguments.of("listBounces", (Call) c -> c.listBounces(1, new ListBouncesParams(null, null, "a@b.c")), "GET", "/v1/workspaces/1/bounces?email=a%40b.c", null),
            Arguments.of("deleteBounces", (Call) c -> c.deleteBounces(1, List.of("a@b.c")), "DELETE", "/v1/workspaces/1/bounces", "{\"emails\":[\"a@b.c\"]}"),
            Arguments.of("listUnsubscribes", (Call) c -> c.listUnsubscribes(1, new ListUnsubscribesParams(null, null, 4L)), "GET", "/v1/workspaces/1/unsubscribes?unsubscribe_group_id=4", null),
            Arguments.of("deleteUnsubscribes", (Call) c -> c.deleteUnsubscribes(1, List.of("a@b.c")), "DELETE", "/v1/workspaces/1/unsubscribes", "{\"emails\":[\"a@b.c\"]}"),
            Arguments.of("listApiKeys", (Call) c -> c.listApiKeys(1), "GET", "/v1/workspaces/1/api_keys", null),
            Arguments.of("createApiKey", (Call) c -> c.createApiKey(1, new ApiKeyRequest("k", "t1", null)), "POST", "/v1/workspaces/1/api_keys", "{\"name\":\"k\",\"track_id\":\"t1\"}"),
            Arguments.of("getApiKey", (Call) c -> c.getApiKey(1, "k1"), "GET", "/v1/workspaces/1/api_keys/k1", null),
            Arguments.of("updateApiKey", (Call) c -> c.updateApiKey(1, "k1", new ApiKeyRequest(null, null, List.of())), "PATCH", "/v1/workspaces/1/api_keys/k1", "{\"allowed_ips\":[]}"),
            Arguments.of("deleteApiKey", (Call) c -> c.deleteApiKey(1, "k1"), "DELETE", "/v1/workspaces/1/api_keys/k1", null),
            Arguments.of("listDomainFleetRadar", (Call) c -> c.listDomainFleetRadar(new ListDomainFleetRadarParams(7, null, null)), "GET", "/v1/analytics/radar/domain-fleet?days=7", null),
            Arguments.of("getQueueDepth", (Call) c -> c.getQueueDepth("t1"), "GET", "/v1/analytics/queue-depth?track_id=t1", null),
            Arguments.of("listGooglePostmasterDomainStats", (Call) c -> c.listGooglePostmasterDomainStats(new GooglePostmasterParams(null, "example.com", null, "2026-11-01", null, null, false)), "GET", "/v1/analytics/google-postmaster/domain-stats?domain=example.com&end_date=2026-11-01", null),
            Arguments.of("listGooglePostmasterComplianceReports", (Call) c -> c.listGooglePostmasterComplianceReports(new GooglePostmasterParams(null, null, null, null, null, null, true)), "GET", "/v1/analytics/google-postmaster/compliance-reports?latest_only=true", null)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requests")
    void sendsTheRightRequest(String name, Call call, String method, String path, String body) throws Exception {
        respond(200, "{}");
        call.run(client);
        RecordedRequest request = server.takeRequest();
        assertEquals(method, request.getMethod());
        assertEquals(path, request.getPath());
        String sent = request.getBody().readUtf8();
        if (body == null) {
            assertEquals("", sent);
        } else {
            assertEquals(MAPPER.readTree(body), MAPPER.readTree(sent));
        }
    }

    @Test
    void decodesNewResponses() throws Exception {
        respond(200, "{\"domain\":\"example.com\",\"dns_records\":[{\"purpose\":\"dmarc\",\"type\":\"TXT\",\"name\":\"_dmarc.example.com.\",\"value\":\"v=DMARC1;p=none;\",\"required\":true,\"verified\":true,\"status\":\"verified\",\"reports_to_laneful\":false}]}");
        DnsRecord record = client.verifyDomain(1, "example.com").dnsRecords().get(0);
        assertEquals("verified", record.status());
        assertEquals(Boolean.FALSE, record.reportsToLaneful());

        respond(200, "{\"webhook\":{\"webhook_id\":9,\"webhook_url\":\"https://x\"},\"signing_secret\":\"s3cr3t\"}");
        CreateWebhookResponse created = client.createWebhook(1, new WebhookConfigRequest("https://x", List.of(), null, null));
        assertEquals("s3cr3t", created.signingSecret());
        assertEquals(9, created.webhook().webhookId());

        respond(200, "{\"start_date\":\"2026-11-01\",\"end_date\":\"2026-11-01\",\"granularity\":\"day\",\"total\":{\"sent\":5,\"delivered\":4},\"stats\":[{\"start_date\":\"2026-11-01\",\"end_date\":\"2026-11-01\",\"opens\":2}]}");
        EmailStats stats = client.getEmailStats(null);
        assertEquals(4, stats.total().delivered());
        assertEquals(2, stats.stats().get(0).opens());

        respond(200, "{\"enabled\":true,\"complete\":false,\"tracks\":{\"t1\":{\"total\":120,\"isp\":{\"Gmail\":80}}}}");
        QueueDepth depth = client.getQueueDepth(null);
        assertEquals(80L, depth.tracks().get("t1").isp().get("Gmail"));

        respond(200, "{\"domains\":[{\"domain\":\"example.com\",\"workspace_id\":null,\"health\":\"critical\"}],\"next_cursor\":\"n\"}");
        ListDomainFleetRadarResponse fleet = client.listDomainFleetRadar(null);
        assertNull(fleet.domains().get(0).workspaceId());
        assertEquals("n", fleet.nextCursor());

        respond(200, "{\"workspaces\":[{\"workspace_id\":1,\"name\":\"w\"}],\"pagination\":{\"next_cursor\":\"p\"}}");
        assertEquals("p", client.listWorkspaces(null).nextCursor());
    }

    @Test
    void verifyDomainExposesStatus() {
        respond(503, "{\"error\":\"not issued yet\"}");
        ApiException e = assertThrows(ApiException.class, () -> client.verifyDomain(1, "example.com"));
        assertEquals(503, e.getStatusCode());
    }

    @Test
    void readsValidationErrorMessage() {
        respond(400, "{\"message\":\"request body has an error: doesn't match schema\"}");
        ApiException e = assertThrows(ApiException.class, () -> client.createWorkspace("w"));
        assertEquals(400, e.getStatusCode());
        assertEquals("request body has an error: doesn't match schema", e.getErrorMessage());
    }

    @Test
    void combinesLaneErrorCodeAndMessage() {
        respond(400, "{\"error\":\"relay_auth_failed\",\"message\":\"SMTP authentication failed\"}");
        ApiException e = assertThrows(ApiException.class, () -> client.getLane("l1"));
        assertEquals("relay_auth_failed: SMTP authentication failed", e.getErrorMessage());
    }

    @Test
    void notFoundWithErrorBodyIsApiError() {
        respond(404, "{\"code\":404,\"error\":\"Workspace not found\"}");
        ApiException e = assertThrows(ApiException.class, () -> client.deleteWorkspace(9));
        assertEquals(404, e.getStatusCode());
        assertEquals("Workspace not found", e.getErrorMessage());
    }

    @Test
    void defaultsToOrganizationHost() throws Exception {
        assertEquals("https://api.laneful.net", LanefulOrgClient.DEFAULT_BASE_URL);
        assertEquals(LanefulOrgClient.DEFAULT_BASE_URL, new LanefulOrgClient("token").getBaseUrl());
    }

    @Test
    void keepsSendingAndOrganizationMethodsApart() {
        assertTrue(java.util.Arrays.stream(LanefulClient.class.getMethods()).noneMatch(m -> m.getName().equals("listDomains")));
        assertTrue(java.util.Arrays.stream(LanefulOrgClient.class.getMethods()).noneMatch(m -> m.getName().equals("sendEmail")));
    }

    @Test
    void sendsSkipSuppressions() throws Exception {
        respond(200, "{\"status\":\"accepted\"}");
        new LanefulClient(server.url("/").toString(), "token").sendEmail(
            new Email.Builder().from(new Address("a@example.com")).to(new Address("b@example.com")).subject("s").textContent("t").build(),
            new MailSettings().withSkipSuppressions(true)
        );
        JsonNode sent = MAPPER.readTree(server.takeRequest().getBody().readUtf8());
        assertTrue(sent.get("mail_settings").get("skip_suppressions").asBoolean());
    }
}
