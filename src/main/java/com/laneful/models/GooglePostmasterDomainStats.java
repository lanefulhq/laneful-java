package com.laneful.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Daily Google Postmaster Tools stats for a domain. Rates are percentages (0.05 = 0.05%).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GooglePostmasterDomainStats(
    @JsonProperty("workspace_id") long workspaceId,
    @JsonProperty("domain") String domain,
    @JsonProperty("date") String date,
    @JsonProperty("spam_rate") double spamRate,
    @JsonProperty("delivery_error_rate") double deliveryErrorRate,
    @JsonProperty("reject_low_ip_reputation_rate") double rejectLowIpReputationRate,
    @JsonProperty("reject_low_domain_reputation_rate") double rejectLowDomainReputationRate,
    @JsonProperty("reject_ip_in_rbls_rate") double rejectIpInRblsRate,
    @JsonProperty("reject_spammy_content_rate") double rejectSpammyContentRate,
    @JsonProperty("reject_bad_ptr_record_rate") double rejectBadPtrRecordRate,
    @JsonProperty("reject_bad_attachment_rate") double rejectBadAttachmentRate,
    @JsonProperty("reject_stamp_policy_rate") double rejectStampPolicyRate,
    @JsonProperty("reject_other_rate") double rejectOtherRate,
    @JsonProperty("temp_fail_anomalous_traffic_rate") double tempFailAnomalousTrafficRate,
    @JsonProperty("temp_fail_other_rate") double tempFailOtherRate,
    @JsonProperty("spf_success_rate") double spfSuccessRate,
    @JsonProperty("dkim_success_rate") double dkimSuccessRate,
    @JsonProperty("dmarc_success_rate") double dmarcSuccessRate,
    @JsonProperty("tls_outbound_rate") double tlsOutboundRate
) {
}
