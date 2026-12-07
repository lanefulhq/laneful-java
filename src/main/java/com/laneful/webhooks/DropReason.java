package com.laneful.webhooks;

/**
 * Reasons Laneful gives in the {@code reason} field of a drop event. Other strings may be added
 * later, so handle unknown values.
 *
 * <p>Delivery events carry {@code queue_time_sec}: seconds from when Laneful accepted the email
 * (or from its send_time, if scheduled) until delivery, including retries.
 */
public final class DropReason {
    public static final String SUPPRESSED = "suppressed";
    public static final String INVALID_X_LANEFUL_API_HEADER = "invalid X-Laneful-API header";
    public static final String SMTP_LOOP = "SMTP loop";
    public static final String UNKNOWN = "unknown";

    private DropReason() {
    }
}
