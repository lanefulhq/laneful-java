package com.laneful.examples;

import com.laneful.client.LanefulOrgClient;
import com.laneful.exceptions.ApiException;
import com.laneful.exceptions.HttpException;
import com.laneful.exceptions.ValidationException;
import com.laneful.models.ListDomainSpamRatioRadarParams;
import com.laneful.models.ListGooglePostmasterSpamReportsParams;
import com.laneful.models.ListSndsReportsParams;

import java.time.LocalDate;
import java.util.List;

public class AnalyticsExample {
    public static void main(String[] args) {
        String baseUrl = envOr("LANEFUL_ORG_BASE_URL", LanefulOrgClient.DEFAULT_BASE_URL);
        String authToken = System.getenv("LANEFUL_ORG_AUTH_TOKEN");

        if (authToken == null) {
            System.err.println("Missing LANEFUL_ORG_AUTH_TOKEN");
            System.exit(1);
        }

        try {
            LanefulOrgClient org = new LanefulOrgClient(authToken, java.time.Duration.ofSeconds(30), null, baseUrl);
            String start = LocalDate.now().minusDays(7).toString();
            String end = LocalDate.now().toString();

            var radar = org.listDomainSpamRatioRadar(new ListDomainSpamRatioRadarParams(
                List.of(), null, start, end, null, null
            ));
            radar.radar().forEach(entry ->
                System.out.println(entry.date() + " " + entry.domain() + " @" + entry.esp() + ": " + entry.spamRatio() + "%")
            );

            var postmaster = org.listGooglePostmasterSpamReports(
                new ListGooglePostmasterSpamReportsParams(List.of(), "example.com", null, null, null, null)
            );
            postmaster.spamReports().forEach(report ->
                System.out.println(report.date() + " " + report.domain() + ": " + report.spamRatio() + "%")
            );

            var snds = org.listSndsReports(new ListSndsReportsParams(null, null, null, null, null));
            snds.sndsReports().forEach(report ->
                System.out.println(report.date() + " " + report.ip() + ": filter=" + report.filterResult()
                    + " complaint=" + report.complaintRate() + "%")
            );
        } catch (ValidationException | ApiException | HttpException e) {
            System.err.println("Analytics API error: " + e.getMessage());
        }
    }

    private static String envOr(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? fallback : value;
    }
}
