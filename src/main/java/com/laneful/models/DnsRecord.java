package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A DNS record a domain needs. Names and CNAME values are fully qualified and end with a dot;
 * TXT values are the literal record content.
 *
 * <p>{@code purpose} is return_path, dkim1, dkim2, dmarc or tracking (the only optional record, for
 * open and click tracking). For dmarc the value is a suggested record: if the domain already has one,
 * keep it (only one may exist). {@code status} (verified, missing, invalid or multiple_records) and
 * {@code reportsToLaneful} (dmarc only) are returned only by verifyDomain; they are null otherwise.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DnsRecord(
    @JsonProperty("purpose") String purpose,
    @JsonProperty("type") String type,
    @JsonProperty("name") String name,
    @JsonProperty("value") String value,
    @JsonProperty("required") boolean required,
    @JsonProperty("verified") boolean verified,
    @JsonProperty("status") String status,
    @JsonProperty("reports_to_laneful") Boolean reportsToLaneful
) {
}
