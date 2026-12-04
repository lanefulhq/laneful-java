# Laneful Java Client

A Java client library for the Laneful email API.

## Requirements

- Java 21 or higher
- Maven 3.6 or higher

## Installation

### Maven

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.laneful</groupId>
    <artifactId>laneful-java</artifactId>
    <version>2.0.0</version>
</dependency>
```

### Building from Source

```bash
git clone https://github.com/lanefulhq/laneful-java.git
cd laneful-java
mvn clean install
```

## Two clients

Laneful has two APIs on different hosts, and each takes its own kind of API key, so the SDK has two clients
in `com.laneful.client`:

| Client | Host | API key type | Use it for |
| --- | --- | --- | --- |
| `LanefulClient` | your account's sending host, e.g. `https://your-endpoint.send.laneful.net` | `send_only` or `full_access` | sending email |
| `LanefulOrgClient` | `https://api.laneful.net` | `api_only`, `read_only` or `full_access` | workspaces, lanes, tracks, domains, unsubscribe groups, webhooks, suppressions, API keys, usage and analytics |

Only a `full_access` key works with both. An organization API key scoped to one workspace can only call that
workspace's endpoints; the organization-wide ones (workspaces, lanes, tracks, usage and analytics) need a key for
the whole organization.

A `read_only` key can call only the methods that read (GET), and can't read a webhook's signing
secret; anything else is rejected with a 403.

```java
LanefulClient client = new LanefulClient(sendingBaseUrl, sendKey);
LanefulOrgClient org = new LanefulOrgClient(orgKey); // https://api.laneful.net
```

### Upgrading from 1.x

2.0 moves every organization method (domains, unsubscribe groups, analytics and the rest) from `LanefulClient` to
`LanefulOrgClient`. Sending is unchanged. Replace `new LanefulClient("https://api.laneful.net", key)` with
`new LanefulOrgClient(key)`.

## Quick Start

```java
import com.laneful.client.LanefulClient;
import com.laneful.models.Email;
import com.laneful.models.Address;

// Create client
LanefulClient client = new LanefulClient(
    "https://your-endpoint.send.laneful.net",
    "your-auth-token"
);

// Create email
Email email = new Email.Builder()
    .from(new Address("sender@example.com", "Your Name"))
    .to(new Address("recipient@example.com", "Recipient Name"))
    .subject("Hello from Laneful")
    .textContent("This is a test email.")
    .htmlContent("<h1>This is a test email.</h1>")
    .build();

// Send email
try {
    Map<String, Object> response = client.sendEmail(email);
    System.out.println("Email sent successfully");
} catch (Exception e) {
    System.err.println("Failed to send email: " + e.getMessage());
}
```

## Examples

The SDK includes comprehensive examples demonstrating all features. They are a separate Maven project in the [`examples/`](examples/) directory (sources under `examples/src/main/java/com/laneful/examples/`).

To run any example:

```bash
# Compile and run an example from the examples project
cd examples
mvn compile exec:java -Dexec.mainClass="com.laneful.examples.BasicEmailExample"
```

## Features

- Send single or multiple emails
- Plain text and HTML content
- Email templates with dynamic data
- File attachments
- Email tracking (opens, clicks, unsubscribes)
- Custom headers and reply-to addresses
- Visible `from_header` and request-level `mail_settings`
- Scheduled sending
- Webhook signature verification
- Domain management (list, create, verify, update email track, delete)
- Unsubscribe groups
- Deliverability analytics (spam-ratio radar, Google Postmaster, Microsoft SNDS)

## Examples

### Template Email

```java
Email email = new Email.Builder()
    .from(new Address("sender@example.com"))
    .to(new Address("user@example.com"))
    .subject("Welcome!") // Required, also for template emails
    .templateId("welcome-template")
    .templateData(Map.of(
        "name", "John Doe",
        "company", "Acme Corp"
    ))
    .build();

Map<String, Object> response = client.sendEmail(email);
```

### Email with Attachments

```java
import com.laneful.models.Attachment;
import java.nio.file.Paths;

// Create attachment from file
Attachment attachment = Attachment.fromFile(Paths.get("/path/to/document.pdf"));

Email email = new Email.Builder()
    .from(new Address("sender@example.com"))
    .to(new Address("user@example.com"))
    .subject("Document Attached")
    .textContent("Please find the document attached.")
    .attachment(attachment)
    .build();

Map<String, Object> response = client.sendEmail(email);
```

### Email with Tracking

```java
import com.laneful.models.TrackingSettings;

TrackingSettings tracking = new TrackingSettings(true, true, true);

Email email = new Email.Builder()
    .from(new Address("sender@example.com"))
    .to(new Address("user@example.com"))
    .subject("Tracked Email")
    .htmlContent("<p>This email is tracked.</p>")
    .tracking(tracking)
    .build();

Map<String, Object> response = client.sendEmail(email);
```

### Multiple Recipients

```java
Email email = new Email.Builder()
    .from(new Address("sender@example.com"))
    .to(new Address("user1@example.com"))
    .to(new Address("user2@example.com", "User Two"))
    .cc(new Address("cc@example.com"))
    .bcc(new Address("bcc@example.com"))
    .subject("Multiple Recipients")
    .textContent("This email has multiple recipients.")
    .build();

Map<String, Object> response = client.sendEmail(email);
```

### Scheduled Email

```java
import java.time.Instant;

// Schedule for 24 hours from now
long sendTime = Instant.now().plusSeconds(24 * 60 * 60).getEpochSecond();

Email email = new Email.Builder()
    .from(new Address("sender@example.com"))
    .to(new Address("user@example.com"))
    .subject("Scheduled Email")
    .textContent("This email was scheduled.")
    .sendTime(sendTime)
    .build();

Map<String, Object> response = client.sendEmail(email);
```

### Multiple Emails

```java
List<Email> emails = List.of(
    new Email.Builder()
        .from(new Address("sender@example.com"))
        .to(new Address("user1@example.com"))
        .subject("Email 1")
        .textContent("First email content.")
        .build(),
    new Email.Builder()
        .from(new Address("sender@example.com"))
        .to(new Address("user2@example.com"))
        .subject("Email 2")
        .textContent("Second email content.")
        .build()
);

Map<String, Object> response = client.sendEmails(emails);
```

### Visible From header

```java
Email email = new Email.Builder()
    .from(new Address("sender@example.com", "Your Name"))
    .to(new Address("user@example.com"))
    .subject("Hello")
    .textContent("Hello")
    .fromHeader(new Address("newsletter@example.com", "Newsletter"))
    .build();
```

### Mail settings (sandbox and message IDs)

```java
Map<String, Object> response = client.sendEmail(
    email,
    new MailSettings(true, true)
);
// response.get("message_ids") is present when returnMessageIds is true
```

Set `skipSuppressions` to send even to addresses on the workspace's bounce and unsubscribe suppression lists, for senders that keep their own suppression list. Sandbox mode skips validation of the emails and the API key, and returning message IDs needs exactly one recipient per email. A send that fails with HTTP 408 may already have been partly accepted: retry it with the same idempotency key.


### Duplicate send protection

Pass an idempotency key (1 to 36 bytes) and reuse it when you retry a send, for example after a timeout. The client does not retry on its own.

```java
Map<String, Object> response = client.sendEmail(
    email,
    new MailSettings().withIdempotencyKey("order-" + orderId)
);
```

Laneful remembers a key per organization for one hour. A repeated request with the same key gets status `accepted` with no message IDs and sends nothing, even if the emails differ, so use a new key for every distinct send. Detection is best effort. A request that fails with HTTP 500 doesn't keep its key, so a retry with it is processed as a new request: before resending after a 500, check your webhook events (a `request` event means Laneful accepted the email). Sandbox mode requests are not deduplicated. A key outside 1 to 36 bytes throws `IllegalArgumentException`.

### Tracking with an unsubscribe group

```java
TrackingSettings tracking = new TrackingSettings(
    true,
    true,
    true,
    123L,
    // ignored if unsubscribeGroupId is set
    "Newsletters"
);
```

### Custom Timeout

```java
import java.time.Duration;

LanefulClient client = new LanefulClient(
    "https://your-endpoint.send.laneful.net",
    "your-auth-token",
    Duration.ofSeconds(60) // 60 second timeout
);
```

## Webhook Verification

The Java SDK provides comprehensive webhook handling with signature verification, payload parsing, and validation. See `examples/src/main/java/com/laneful/examples/WebhookReceiverExample.java` for a runnable HTTP receiver.

### Basic Signature Verification

```java
import com.laneful.webhooks.WebhookVerifier;

// In your webhook handler
String payload = request.getBody(); // Get the raw request body
String signature = request.getHeader("x-webhook-signature");
String secret = "your-webhook-secret";

if (WebhookVerifier.verifySignature(secret, payload, signature)) {
    // Process webhook data
    WebhookVerifier.WebhookData webhookData = WebhookVerifier.parseWebhookPayload(payload);
    // Handle webhook events
} else {
    // Invalid signature
    response.setStatus(401);
}
```

### Advanced Webhook Processing

```java
import com.laneful.webhooks.WebhookVerifier;
import java.util.Map;

// Complete webhook verification and processing workflow
try {
    // Step 1: Get raw payload
    String payload = request.getBody();
    
    // Step 2: Extract signature from headers (supports multiple formats)
    String signature = WebhookVerifier.extractSignatureFromHeaders(getHeaders(request));
    
    // Step 3: Verify signature (supports sha256= prefix)
    if (!WebhookVerifier.verifySignature(webhookSecret, payload, signature)) {
        throw new SecurityException("Invalid webhook signature");
    }
    
    // Step 4: Parse and validate payload structure
    WebhookVerifier.WebhookData webhookData = WebhookVerifier.parseWebhookPayload(payload);
    
    // Step 5: Process events (handles both batch and single event formats)
    for (Map<String, Object> event : webhookData.getEvents()) {
        String eventType = (String) event.get("event");
        String email = (String) event.get("email");
        
        switch (eventType) {
            case "request":
                handleRequestEvent(event);
                break;
            case "delivery":
                handleDeliveryEvent(event);
                break;
            case "open":
                handleOpenEvent(event);
                break;
            case "click":
                handleClickEvent(event);
                break;
            // ... handle other event types
        }
    }
    
} catch (IllegalArgumentException e) {
    // Payload validation error
    response.setStatus(400);
} catch (Exception e) {
    // Other errors
    response.setStatus(401);
}
```

### Supported Event Types

- `request` - Send request accepted
- `delivery` - Email delivered successfully
- `open` - Email opened by recipient
- `click` - Link clicked in email
- `bounce` - Email bounced (hard or soft)
- `drop` - Email dropped (spam, invalid, etc.)
- `spam_complaint` - Recipient marked email as spam
- `unsubscribe` - Recipient unsubscribed

`parseWebhookPayload` keeps events of types not listed here instead of rejecting the payload, so new event types don't break your endpoint; skip the ones you don't handle.

### Event Fields

Each parsed event map contains every field Laneful sends. Every event has `id`, `event`, `email`, `message_id`, `lane_id`, `tag`, `timestamp` and `metadata` (the `webhookData` sent with the email); `lane_id` is empty on `request` events. Event-specific fields such as `url`, `client_ip`, `is_machine`, `code`, `is_hard`, `classification`, `reason` and `mx_host` are included too. `id` is unique per event and stays the same when Laneful delivers the event again on retry or in a batch, so use it to skip events you have already processed.

`event`, `email`, `lane_id`, `message_id`, `timestamp`, `tag`, `url`, `text`, `reason`, `unsubscribe_group_id` and the `client_*` fields are strings; other fields keep their JSON types.

### Batch Mode Support

The webhook handler automatically detects and processes both single events and batch events:

```java
WebhookVerifier.WebhookData webhookData = WebhookVerifier.parseWebhookPayload(payload);

if (webhookData.isBatch()) {
    // Processing multiple events in batch mode
    System.out.println("Processing " + webhookData.getEvents().size() + " events in batch");
} else {
    // Processing single event
    System.out.println("Processing single event");
}
```

## Error Handling

```java
import com.laneful.exceptions.*;

try {
    Map<String, Object> response = client.sendEmail(email);
    System.out.println("Email sent successfully");
} catch (ValidationException e) {
    // Invalid input data
    System.err.println("Validation error: " + e.getMessage());
} catch (ApiException e) {
    // API returned an error
    System.err.println("API error: " + e.getMessage());
    System.err.println("Status code: " + e.getStatusCode());
    System.err.println("Error message: " + e.getErrorMessage());
} catch (HttpException e) {
    // Network or HTTP-level error
    System.err.println("HTTP error: " + e.getMessage());
    System.err.println("Status code: " + e.getStatusCode());
} catch (Exception e) {
    // Other unexpected errors
    System.err.println("Unexpected error: " + e.getMessage());
}
```

## API Reference

### LanefulClient

#### Constructors

- `LanefulClient(String baseUrl, String authToken)` - Creates client with default timeout (30 seconds)
- `LanefulClient(String baseUrl, String authToken, Duration timeout)` - Creates client with custom timeout
- `LanefulClient(String baseUrl, String authToken, Duration timeout, OkHttpClient httpClient)` - Creates client with custom HTTP client

#### Methods

- `Map<String, Object> sendEmail(Email email)` / `sendEmail(Email email, MailSettings settings)`
- `Map<String, Object> sendEmails(List<Email> emails)` / `sendEmails(List<Email> emails, MailSettings settings)`

### LanefulOrgClient

#### Constructors

- `LanefulOrgClient(String authToken)` - Creates a client for `https://api.laneful.net` with the default timeout (30 seconds)
- `LanefulOrgClient(String authToken, Duration timeout)` - Creates client with custom timeout
- `LanefulOrgClient(String authToken, Duration timeout, OkHttpClient httpClient)` - Creates client with custom HTTP client
- `LanefulOrgClient(String authToken, Duration timeout, OkHttpClient httpClient, String baseUrl)` - Points the client at another host, such as a test server

#### Methods

Everything in [Domain, unsubscribe groups, and analytics](#domain-unsubscribe-groups-and-analytics), including:

- `ListUnsubscribeGroupsResponse listUnsubscribeGroups(long workspaceId, ListUnsubscribeGroupsParams params)`
- `UnsubscribeGroup createUnsubscribeGroup(long workspaceId, String name)`
- `UnsubscribeGroup updateUnsubscribeGroup(long workspaceId, long unsubscribeGroupId, String name)`
- `ListDomainsResponse listDomains(long workspaceId, ListDomainsParams params)`
- `Domain getDomain(long workspaceId, String domain)`
- `Domain createDomain(long workspaceId, CreateDomainRequest request)`
- `Domain updateDomain(long workspaceId, String domain, UpdateDomainRequest request)`
- `Domain verifyDomain(long workspaceId, String domain)`
- `SuccessResponse deleteDomain(long workspaceId, String domain)`
- `ListDomainSpamRatioRadarResponse listDomainSpamRatioRadar(ListDomainSpamRatioRadarParams params)`
- `ListGooglePostmasterSpamReportsResponse listGooglePostmasterSpamReports(ListGooglePostmasterSpamReportsParams params)`
- `ListSndsReportsResponse listSndsReports(ListSndsReportsParams params)`

### Email.Builder

#### Required Fields

- `from(Address from)` - Sender address

#### Optional Fields

- `to(Address to)` / `to(String email)` / `to(String email, String name)` - Recipient addresses
- `cc(Address cc)` / `cc(String email)` / `cc(String email, String name)` - CC addresses
- `bcc(Address bcc)` / `bcc(String email)` / `bcc(String email, String name)` - BCC addresses
- `subject(String subject)` - Email subject
- `textContent(String textContent)` - Plain text content
- `htmlContent(String htmlContent)` - HTML content
- `templateId(String templateId)` - Template ID
- `templateData(Map<String, Object> templateData)` - Template data
- `attachment(Attachment attachment)` - File attachments
- `headers(Map<String, String> headers)` - Custom headers
- `replyTo(Address replyTo)` / `replyTo(String email)` / `replyTo(String email, String name)` - Reply-to address
- `sendTime(Long sendTime)` - Scheduled send time (Unix timestamp)
- `webhookData(Map<String, String> webhookData)` - Webhook data
- `tag(String tag)` - Email tag
- `tracking(TrackingSettings tracking)` - Tracking settings
- `fromHeader(Address fromHeader)` / `fromHeader(String email)` / `fromHeader(String email, String name)` - Visible From header

### Address

- `Address(String email)` - Creates address with email only
- `Address(String email, String name)` - Creates address with email and name

### Attachment

- `Attachment.fromFile(File file)` - Creates attachment from file
- `Attachment.fromFile(Path path)` - Creates attachment from file path
- `Attachment(String filename, String contentType, String content)` - Creates attachment from raw data

### TrackingSettings

- `TrackingSettings(boolean opens, boolean clicks, boolean unsubscribes)` - Creates tracking settings
- `TrackingSettings(boolean opens, boolean clicks, boolean unsubscribes, Long unsubscribeGroupId, String unsubscribeGroupName)` - Tracking with an unsubscribe group

### MailSettings

- `MailSettings(Boolean sandboxMode, Boolean returnMessageIds)` - Request-level send options
- `MailSettings(Boolean sandboxMode, Boolean returnMessageIds, String idempotencyKey)` - With an idempotency key (1 to 36 bytes)
- `MailSettings withIdempotencyKey(String idempotencyKey)` - Copy with the given idempotency key

## Domain, unsubscribe groups, and analytics

These endpoints are on `LanefulOrgClient`, which calls the organization API host with an `api_only`, `read_only` or
`full_access` key:

```java
LanefulOrgClient org = new LanefulOrgClient("your-org-api-key");
```

### Unsubscribe groups

```java
var groups = org.listUnsubscribeGroups(42, new ListUnsubscribeGroupsParams(null, 50, null));
var created = org.createUnsubscribeGroup(42, "Newsletters");
var updated = org.updateUnsubscribeGroup(42, created.unsubscribeGroupId(), "Weekly Newsletters");
```

### Domains

```java
var list = org.listDomains(42, new ListDomainsParams(null, 50, null));
Domain domain = org.createDomain(42, new CreateDomainRequest("mydomain.com", "tracking", "return-path"));
domain = org.getDomain(42, "mydomain.com");
domain = org.verifyDomain(42, "mydomain.com");

// Set the email track; pass "" to clear it, or omit emailTrackId to leave it unchanged
domain = org.updateDomain(42, "mydomain.com", new UpdateDomainRequest("e59f0a35-05bc-4516-b585-c06f69c3e67e"));

org.deleteDomain(42, "mydomain.com");
```

### Deliverability analytics

```java
var radar = org.listDomainSpamRatioRadar(new ListDomainSpamRatioRadarParams(
    List.of(1L, 2L),
    "example.com",
    "2026-09-01",
    "2026-09-08",
    null,
    null
));

var postmaster = org.listGooglePostmasterSpamReports(
    new ListGooglePostmasterSpamReportsParams(List.of(), "example.com", null, null, null, null)
);

var snds = org.listSndsReports(new ListSndsReportsParams("203.0.113.5", null, null, null, null));
```

### WebhookVerifier

#### Signature Verification
- `boolean verifySignature(String secret, String payload, String signature)` - Verifies webhook signature (supports sha256= prefix)
- `String generateSignature(String secret, String payload)` - Generates signature for payload
- `String generateSignature(String secret, String payload, boolean includePrefix)` - Generates signature with optional prefix

#### Payload Processing
- `WebhookData parseWebhookPayload(String payload)` - Parse and validate webhook payload structure
- `String getSignatureHeaderName()` - Get the correct header name for webhook signatures
- `String extractSignatureFromHeaders(Map<String, String> headers)` - Extract signature from HTTP headers

#### WebhookData
- `boolean isBatch()` - Returns true if payload contains multiple events
- `List<Map<String, Object>> getEvents()` - Returns list of parsed events, each with every field Laneful sent

### Workspaces, lanes, tracks, webhooks, suppressions and API keys

`LanefulOrgClient` covers the whole Organization API. Lanes are sending paths (a dedicated IP or your own SMTP relay), tracks group lanes, and an API key sends through a track. Webhooks are limited to 5 per workspace; creating one returns its signing secret, and updating one replaces it whole, so a batch mode or transformation type you leave out resets to `false` and `laneful`. A new API key's secret is only returned when it is created. For a relay lane, TLS on means TLS from the start of the connection (implicit TLS, usually port 465); leave it off for STARTTLS (usually port 587).

```java
Workspace ws = org.createWorkspace("Marketing");

CreateLaneResponse lane = org.createLane(CreateLaneRequest.relayLane(
    "Relay", new CreateRelayLane("smtp.example.com", "user", "secret", 465, true)));
TrackResponse track = org.createTrack(new CreateTrackRequest("Transactional", null, List.of(lane.laneId())));

CreateWebhookResponse hook = org.createWebhook(ws.workspaceId(), new WebhookConfigRequest(
    "https://example.com/hooks/laneful", List.of("bounce", "drop"), null, null));
System.out.println(hook.signingSecret()); // verify payloads with it

ApiKeyResponse key = org.createApiKey(ws.workspaceId(),
    new ApiKeyRequest("Backend", track.track().trackId(), null));
System.out.println(key.apiKey().key()); // only returned now

org.deleteBounces(ws.workspaceId(), List.of("user@example.com"));
org.deleteUnsubscribes(ws.workspaceId(), List.of("user@example.com"));

EmailStats stats = org.getEmailStats(new TimeSeriesParams(List.of(), null, null, "day"));
ListDomainFleetRadarResponse fleet = org.listDomainFleetRadar(null);
QueueDepth depth = org.getQueueDepth(null);
```

Email stats count events on the UTC day they happened, so a day can show more deliveries than sends. The domain fleet radar ranks every sending domain by deliverability health (worst first), and queue depth (enterprise only) shows mail waiting for delivery per track and mailbox provider. `verifyDomain` now returns each required DNS record with its status (`verified`, `missing`, `invalid` or `multiple_records`); it fails with 429 when checks are rate limited and 503 when DNS lookups are unavailable, so retry those later.


## Exception Types

- `ValidationException` - Thrown when input validation fails
- `ApiException` - Thrown when the API returns an error response
- `HttpException` - Thrown when HTTP communication fails
- `LanefulException` - Base exception class for all SDK exceptions

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
