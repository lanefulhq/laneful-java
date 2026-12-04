package com.laneful.models;

import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request-level mail settings.
 *
 * <p>{@code sandboxMode} accepts the request without validating the emails or the API key; nothing
 * is stored or sent. {@code returnMessageIds} adds message IDs to the response, one per email in
 * request order; every email must then have exactly one recipient across to, cc and bcc.
 *
 * <p>{@code idempotencyKey} protects against duplicate sends: Laneful accepts a key once per
 * organization for one hour. A repeated request with the same key is answered with status
 * "accepted" (and no message IDs) and sends nothing. Keys are 1 to 36 bytes. The body isn't
 * compared, so use a new key for every distinct request; after a timeout (HTTP 408) retry with
 * the same key.
 *
 * <p>{@code skipSuppressions} sends every email in the request even to recipients on the
 * suppression list (hard bounces and unsubscribes, global or from the email's unsubscribe group).
 * Use it only for mail the recipient must get regardless, such as password resets or legal
 * notices: it can hurt sender reputation, and sending marketing mail to unsubscribed addresses can
 * break anti-spam laws. The suppression list itself doesn't change, and unsubscribe links and
 * headers still follow the tracking settings.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MailSettings(
    @JsonProperty("sandbox_mode") Boolean sandboxMode,
    @JsonProperty("return_message_ids") Boolean returnMessageIds,
    @JsonProperty("idempotency_key") String idempotencyKey,
    @JsonProperty("skip_suppressions") Boolean skipSuppressions
) {
    /**
     * @throws IllegalArgumentException If idempotencyKey is set and not 1 to 36 bytes long
     */
    public MailSettings {
        if (idempotencyKey != null) {
            int length = idempotencyKey.getBytes(StandardCharsets.UTF_8).length;
            if (length < 1 || length > 36) {
                throw new IllegalArgumentException("idempotencyKey must contain between 1 and 36 bytes");
            }
        }
    }

    public MailSettings(Boolean sandboxMode, Boolean returnMessageIds, String idempotencyKey) {
        this(sandboxMode, returnMessageIds, idempotencyKey, null);
    }

    public MailSettings(Boolean sandboxMode, Boolean returnMessageIds) {
        this(sandboxMode, returnMessageIds, null, null);
    }

    public MailSettings() {
        this(null, null, null, null);
    }

    /**
     * Returns a copy of these settings with the given idempotency key.
     */
    public MailSettings withIdempotencyKey(String idempotencyKey) {
        return new MailSettings(sandboxMode, returnMessageIds, idempotencyKey, skipSuppressions);
    }

    /**
     * Returns a copy of these settings that skips (true) or applies the suppression list.
     */
    public MailSettings withSkipSuppressions(Boolean skipSuppressions) {
        return new MailSettings(sandboxMode, returnMessageIds, idempotencyKey, skipSuppressions);
    }
}
