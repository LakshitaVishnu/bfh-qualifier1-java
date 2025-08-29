package org.example.bfh.runner;

import org.example.bfh.dto.GenerateWebhookResponse;
import org.example.bfh.service.HiringClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class AppRunner implements ApplicationRunner {

    private final HiringClient hiringClient;

    public AppRunner(HiringClient hiringClient) {
        this.hiringClient = hiringClient;
    }

    @Value("${bfh.name}")
    private String name;

    @Value("${bfh.regNo}")
    private String regNo;

    @Value("${bfh.email}")
    private String email;

    @Value("${bfh.finalQuery:}")
    private String finalQuery;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("===> Step 1: Generating webhook...");
        GenerateWebhookResponse resp = hiringClient.generateWebhook(name, regNo, email);

        if (resp == null || resp.getAccessToken() == null) {
            throw new IllegalStateException("Failed to generate webhook or missing accessToken");
        }

        System.out.println("Received webhook and accessToken.");
        System.out.println("webhook: " + resp.getWebhook());
        System.out.println("accessToken: [hidden]");

        int lastTwoDigits = extractLastTwoDigits(regNo);
        boolean isOdd = (lastTwoDigits % 2) == 1;
        System.out.println("Your regNo last two digits = " + lastTwoDigits + " → " + (isOdd ? "ODD → Question 1" : "EVEN → Question 2"));

        if (finalQuery == null || finalQuery.isBlank()) {
            System.out.println("⚠ ERROR: bfh.finalQuery is empty. Solve the SQL and add it in application.yml, then rerun.");
            return;
        }

        storeFinalQueryToFile(finalQuery);

        System.out.println("===> Step 2: Submitting finalQuery...");
        ResponseEntity<String> submitResp = hiringClient.submitFinalQuery(resp.getAccessToken(), finalQuery);

        System.out.println("Submission status: " + submitResp.getStatusCode());
        System.out.println("Submission response body: " + submitResp.getBody());
    }

    private int extractLastTwoDigits(String regNo) {
        String digits = regNo.replaceAll("\\D", "");
        if (digits.length() >= 2) {
            return Integer.parseInt(digits.substring(digits.length() - 2));
        } else if (digits.length() == 1) {
            return Integer.parseInt(digits);
        } else {
            throw new IllegalArgumentException("regNo has no digits to check odd/even.");
        }
    }

    private void storeFinalQueryToFile(String finalQuery) throws IOException {
        Path out = Path.of("solution.txt");
        Files.writeString(out, finalQuery);
        System.out.println("Saved finalQuery to " + out.toAbsolutePath());
    }
}
