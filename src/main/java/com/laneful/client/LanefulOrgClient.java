package com.laneful.client;

import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.ApiKeyRequest;
import com.laneful.models.ApiKeyResponse;
import com.laneful.models.CreateDomainRequest;
import com.laneful.models.CreateLaneRequest;
import com.laneful.models.CreateLaneResponse;
import com.laneful.models.CreateTrackRequest;
import com.laneful.models.CreateWebhookResponse;
import com.laneful.models.Domain;
import com.laneful.models.EmailStats;
import com.laneful.models.EmailUsage;
import com.laneful.models.GooglePostmasterParams;
import com.laneful.models.Lane;
import com.laneful.models.ListApiKeysResponse;
import com.laneful.models.ListBouncesParams;
import com.laneful.models.ListBouncesResponse;
import com.laneful.models.ListDomainFleetRadarParams;
import com.laneful.models.ListDomainFleetRadarResponse;
import com.laneful.models.ListDomainSpamRatioRadarParams;
import com.laneful.models.ListDomainSpamRatioRadarResponse;
import com.laneful.models.ListDomainsParams;
import com.laneful.models.ListDomainsResponse;
import com.laneful.models.ListGooglePostmasterComplianceReportsResponse;
import com.laneful.models.ListGooglePostmasterDomainStatsResponse;
import com.laneful.models.ListGooglePostmasterSpamReportsParams;
import com.laneful.models.ListGooglePostmasterSpamReportsResponse;
import com.laneful.models.ListLanesParams;
import com.laneful.models.ListLanesResponse;
import com.laneful.models.ListSndsReportsParams;
import com.laneful.models.ListSndsReportsResponse;
import com.laneful.models.ListTracksResponse;
import com.laneful.models.ListUnsubscribeGroupsParams;
import com.laneful.models.ListUnsubscribeGroupsResponse;
import com.laneful.models.ListUnsubscribesParams;
import com.laneful.models.ListUnsubscribesResponse;
import com.laneful.models.ListWebhooksResponse;
import com.laneful.models.ListWorkspacesParams;
import com.laneful.models.ListWorkspacesResponse;
import com.laneful.models.PageParams;
import com.laneful.models.QueueDepth;
import com.laneful.models.SuccessResponse;
import com.laneful.models.TimeSeriesParams;
import com.laneful.models.TrackResponse;
import com.laneful.models.UnsubscribeGroup;
import com.laneful.models.UnsubscribeGroupResponse;
import com.laneful.models.UpdateDomainRequest;
import com.laneful.models.UpdateTrackRequest;
import com.laneful.models.WebhookConfigRequest;
import com.laneful.models.WebhookConfigResponse;
import com.laneful.models.WebhookSecretResponse;
import com.laneful.models.Workspace;
import okhttp3.OkHttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Client for the organization API: workspaces, lanes, tracks, domains, unsubscribe groups,
 * webhooks, bounces and unsubscribes, API keys, usage and deliverability analytics.
 *
 * <p>It needs an api_only, read_only or full_access API key. A key scoped to one workspace can only call
 * that workspace's endpoints.
 */
public class LanefulOrgClient extends BaseClient {

    /** Host of the organization API. */
    public static final String DEFAULT_BASE_URL = "https://api.laneful.net";

    /**
     * Creates an organization API client with an api_only, read_only or full_access API key.
     */
    public LanefulOrgClient(String authToken) throws ValidationException {
        this(authToken, DEFAULT_TIMEOUT);
    }

    /**
     * Creates an organization API client with a custom timeout.
     */
    public LanefulOrgClient(String authToken, Duration timeout) throws ValidationException {
        this(authToken, timeout, null);
    }

    /**
     * Creates an organization API client with a custom HTTP client.
     */
    public LanefulOrgClient(String authToken, Duration timeout, OkHttpClient httpClient) throws ValidationException {
        this(authToken, timeout, httpClient, DEFAULT_BASE_URL);
    }

    /**
     * Creates an organization API client for another host, such as a test server.
     */
    public LanefulOrgClient(String authToken, Duration timeout, OkHttpClient httpClient, String baseUrl)
            throws ValidationException {
        super(baseUrl, authToken, timeout, httpClient);
    }

    /**
     * List unsubscribe groups for a workspace.
     */
    public ListUnsubscribeGroupsResponse listUnsubscribeGroups(long workspaceId, ListUnsubscribeGroupsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/unsubscribe-groups",
            null,
            params == null ? null : params.toQuery(),
            ListUnsubscribeGroupsResponse.class
        );
    }

    /**
     * Create an unsubscribe group in a workspace.
     */
    public UnsubscribeGroup createUnsubscribeGroup(long workspaceId, String name)
            throws ApiException, HttpException {
        UnsubscribeGroupResponse response = request(
            "POST",
            "/workspaces/" + workspaceId + "/unsubscribe-groups",
            Map.of("name", name),
            null,
            UnsubscribeGroupResponse.class
        );
        return response.unsubscribeGroup();
    }

    /**
     * Update an unsubscribe group.
     */
    public UnsubscribeGroup updateUnsubscribeGroup(long workspaceId, long unsubscribeGroupId, String name)
            throws ApiException, HttpException {
        UnsubscribeGroupResponse response = request(
            "PATCH",
            "/workspaces/" + workspaceId + "/unsubscribe-groups/" + unsubscribeGroupId,
            Map.of("name", name),
            null,
            UnsubscribeGroupResponse.class
        );
        return response.unsubscribeGroup();
    }

    /**
     * List sending domains for a workspace.
     */
    public ListDomainsResponse listDomains(long workspaceId, ListDomainsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/domains",
            null,
            params == null ? null : params.toQuery(),
            ListDomainsResponse.class
        );
    }

    /**
     * Get a single sending domain by name.
     */
    public Domain getDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            null,
            null,
            Domain.class
        );
    }

    /**
     * Create a sending domain in a workspace.
     */
    public Domain createDomain(long workspaceId, CreateDomainRequest createRequest)
            throws ApiException, HttpException {
        return request("POST", "/workspaces/" + workspaceId + "/domains", createRequest, null, Domain.class);
    }

    /**
     * Update a domain's mutable settings (currently the email track).
     */
    public Domain updateDomain(long workspaceId, String domain, UpdateDomainRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            updateRequest,
            null,
            Domain.class
        );
    }

    /**
     * Trigger DNS verification for a domain. Each of the returned domain's dnsRecords carries a
     * status. Once the domain is verified and its tracking CNAME points to Laneful, this also
     * issues the tracking hostname's HTTPS certificate; if that fails the domain stays verified and
     * an ApiException is thrown with status 400 (e.g. a CAA record blocks letsencrypt.org), 429
     * (rate limited) or 503 (not issued yet). Verify again to retry.
     */
    public Domain verifyDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain) + "/verify",
            null,
            null,
            Domain.class
        );
    }

    /**
     * Delete a sending domain from a workspace.
     */
    public SuccessResponse deleteDomain(long workspaceId, String domain) throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/domains/" + encodePath(domain),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List domains whose spam complaint ratio reached a critical level.
     */
    public ListDomainSpamRatioRadarResponse listDomainSpamRatioRadar(ListDomainSpamRatioRadarParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/radar/domain-spam-ratio",
            null,
            params == null ? null : params.toQuery(),
            ListDomainSpamRatioRadarResponse.class
        );
    }

    /**
     * List daily Google Postmaster Tools spam-rate reports.
     */
    public ListGooglePostmasterSpamReportsResponse listGooglePostmasterSpamReports(
            ListGooglePostmasterSpamReportsParams params
    ) throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/google-postmaster/spam-reports",
            null,
            params == null ? null : params.toQuery(),
            ListGooglePostmasterSpamReportsResponse.class
        );
    }

    /**
     * List daily Microsoft SNDS reports for the organization's sending IPs.
     */
    public ListSndsReportsResponse listSndsReports(ListSndsReportsParams params)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/analytics/microsoft-snds/reports",
            null,
            params == null ? null : params.toQuery(),
            ListSndsReportsResponse.class
        );
    }

    /**
     * List the organization's workspaces.
     */
    public ListWorkspacesResponse listWorkspaces(ListWorkspacesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces", null, query(params == null ? null : params.toQuery()),
            ListWorkspacesResponse.class
        );
    }

    /**
     * Create a workspace.
     */
    public Workspace createWorkspace(String name)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces",
            Map.of("name", name),
            null,
            Workspace.class
        );
    }

    /**
     * Rename a workspace.
     */
    public SuccessResponse updateWorkspace(long workspaceId, String name)
            throws ApiException, HttpException {
        return request(
            "PUT",
            "/workspaces",
            Map.of("workspace_id", workspaceId, "name", name),
            null,
            SuccessResponse.class
        );
    }

    /**
     * Delete a workspace. Its API keys, domains and webhooks are deleted immediately; its remaining
     * data (bounces, unsubscribes, groups, templates, logs, settings) 30 days later.
     */
    public SuccessResponse deleteWorkspace(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId,
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List the organization's lanes.
     */
    public ListLanesResponse listLanes(ListLanesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/lanes", null, query(params == null ? null : params.toQuery()),
            ListLanesResponse.class
        );
    }

    /**
     * Create an IP lane ({@link CreateLaneRequest#ipLane}) or a relay lane ({@link CreateLaneRequest#relayLane}).
     */
    public CreateLaneResponse createLane(CreateLaneRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/lanes",
            createRequest,
            null,
            CreateLaneResponse.class
        );
    }

    /**
     * Get a lane.
     */
    public Lane getLane(String laneId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/lanes/" + encodePath(laneId),
            null,
            null,
            Lane.class
        );
    }

    /**
     * Delete a lane. Fails with 400 while the lane is in use.
     */
    public SuccessResponse deleteLane(String laneId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/lanes/" + encodePath(laneId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List the organization's tracks (limit: default 50, max 100).
     */
    public ListTracksResponse listTracks(PageParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/tracks", null, query(params == null ? null : params.toQuery()),
            ListTracksResponse.class
        );
    }

    /**
     * Create a track, optionally with lanes.
     */
    public TrackResponse createTrack(CreateTrackRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/tracks",
            createRequest,
            null,
            TrackResponse.class
        );
    }

    /**
     * Get a track.
     */
    public TrackResponse getTrack(String trackId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/tracks/" + encodePath(trackId),
            null,
            null,
            TrackResponse.class
        );
    }

    /**
     * Rename a track, add or remove lanes, or replace its tags.
     */
    public TrackResponse updateTrack(String trackId, UpdateTrackRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/tracks/" + encodePath(trackId),
            updateRequest,
            null,
            TrackResponse.class
        );
    }

    /**
     * Delete a track. Fails with 400 while the track is in use.
     */
    public SuccessResponse deleteTrack(String trackId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/tracks/" + encodePath(trackId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a track's lanes.
     */
    public ListLanesResponse listTrackLanes(String trackId, PageParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/tracks/" + encodePath(trackId) + "/lanes", null, query(params == null ? null : params.toQuery()),
            ListLanesResponse.class
        );
    }

    /**
     * How many emails the organization sent, per UTC day or month. An email counts as sent when
     * Laneful accepts the send request.
     */
    public EmailUsage getEmailUsage(TimeSeriesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/usage/emails", null, query(params == null ? null : params.toQuery()),
            EmailUsage.class
        );
    }

    /**
     * Deliveries, bounces, drops, spam complaints, unsubscribes, opens and clicks of the
     * organization's email, per UTC day or month.
     */
    public EmailStats getEmailStats(TimeSeriesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/stats/emails", null, query(params == null ? null : params.toQuery()),
            EmailStats.class
        );
    }

    /**
     * List a workspace's webhooks.
     */
    public ListWebhooksResponse listWebhooks(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks",
            null,
            null,
            ListWebhooksResponse.class
        );
    }

    /**
     * Create a webhook (at most 5 per workspace) and return it with its signing secret.
     */
    public CreateWebhookResponse createWebhook(long workspaceId, WebhookConfigRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/webhooks",
            createRequest,
            null,
            CreateWebhookResponse.class
        );
    }

    /**
     * Get a webhook.
     */
    public WebhookConfigResponse getWebhook(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            null,
            null,
            WebhookConfigResponse.class
        );
    }

    /**
     * Replace a webhook's configuration; null batchMode and transformationType reset to false and
     * "laneful".
     */
    public WebhookConfigResponse updateWebhook(long workspaceId, long webhookId, WebhookConfigRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            updateRequest,
            null,
            WebhookConfigResponse.class
        );
    }

    /**
     * Delete a webhook.
     */
    public SuccessResponse deleteWebhook(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId,
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * Read a webhook's signing secret. Read Only organization keys can't call this.
     */
    public WebhookSecretResponse getWebhookSecret(long workspaceId, long webhookId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/webhooks/" + webhookId + "/secret",
            null,
            null,
            WebhookSecretResponse.class
        );
    }

    /**
     * List a workspace's bounces.
     */
    public ListBouncesResponse listBounces(long workspaceId, ListBouncesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces/" + workspaceId + "/bounces", null, query(params == null ? null : params.toQuery()),
            ListBouncesResponse.class
        );
    }

    /**
     * Remove addresses from a workspace's bounce list, so email is sent to them again.
     */
    public SuccessResponse deleteBounces(long workspaceId, List<String> emails)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/bounces",
            Map.of("emails", emails),
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a workspace's unsubscribes.
     */
    public ListUnsubscribesResponse listUnsubscribes(long workspaceId, ListUnsubscribesParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/workspaces/" + workspaceId + "/unsubscribes", null, query(params == null ? null : params.toQuery()),
            ListUnsubscribesResponse.class
        );
    }

    /**
     * Remove addresses from a workspace's unsubscribe list.
     */
    public SuccessResponse deleteUnsubscribes(long workspaceId, List<String> emails)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/unsubscribes",
            Map.of("emails", emails),
            null,
            SuccessResponse.class
        );
    }

    /**
     * List a workspace's API keys (without their secrets).
     */
    public ListApiKeysResponse listApiKeys(long workspaceId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/api_keys",
            null,
            null,
            ListApiKeysResponse.class
        );
    }

    /**
     * Create an API key. The returned key is the only time the secret is returned.
     */
    public ApiKeyResponse createApiKey(long workspaceId, ApiKeyRequest createRequest)
            throws ApiException, HttpException {
        return request(
            "POST",
            "/workspaces/" + workspaceId + "/api_keys",
            createRequest,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Get an API key (without its secret).
     */
    public ApiKeyResponse getApiKey(long workspaceId, String apiKeyId)
            throws ApiException, HttpException {
        return request(
            "GET",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            null,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Change an API key's name, track or allowed IPs.
     */
    public ApiKeyResponse updateApiKey(long workspaceId, String apiKeyId, ApiKeyRequest updateRequest)
            throws ApiException, HttpException {
        return request(
            "PATCH",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            updateRequest,
            null,
            ApiKeyResponse.class
        );
    }

    /**
     * Delete an API key.
     */
    public SuccessResponse deleteApiKey(long workspaceId, String apiKeyId)
            throws ApiException, HttpException {
        return request(
            "DELETE",
            "/workspaces/" + workspaceId + "/api_keys/" + encodePath(apiKeyId),
            null,
            null,
            SuccessResponse.class
        );
    }

    /**
     * Deliverability health of every sending domain, with the evidence behind each assessment.
     */
    public ListDomainFleetRadarResponse listDomainFleetRadar(ListDomainFleetRadarParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/radar/domain-fleet", null, query(params == null ? null : params.toQuery()),
            ListDomainFleetRadarResponse.class
        );
    }

    /**
     * Mail queued for delivery per track and mailbox provider (enterprise only). Pass null for all
     * tracks.
     */
    public QueueDepth getQueueDepth(String trackId)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/queue-depth", null, trackId == null || trackId.isEmpty() ? null : List.of(Map.entry("track_id", trackId)),
            QueueDepth.class
        );
    }

    /**
     * Daily Google Postmaster Tools stats (spam, rejection, authentication and TLS rates).
     */
    public ListGooglePostmasterDomainStatsResponse listGooglePostmasterDomainStats(GooglePostmasterParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/google-postmaster/domain-stats", null, query(params == null ? null : params.toQuery()),
            ListGooglePostmasterDomainStatsResponse.class
        );
    }

    /**
     * Google Postmaster Tools verdicts on the Gmail bulk-sender requirements.
     */
    public ListGooglePostmasterComplianceReportsResponse listGooglePostmasterComplianceReports(GooglePostmasterParams params)
            throws ApiException, HttpException {
        return request(
            "GET", "/analytics/google-postmaster/compliance-reports", null, query(params == null ? null : params.toQuery()),
            ListGooglePostmasterComplianceReportsResponse.class
        );
    }
}
