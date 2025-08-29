package org.example.bfh.service;

import org.example.bfh.dto.FinalQueryRequest;
import org.example.bfh.dto.GenerateWebhookRequest;
import org.example.bfh.dto.GenerateWebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HiringClient {
    private final RestTemplate restTemplate;

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String TEST_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    public HiringClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public GenerateWebhookResponse generateWebhook(String name, String regNo, String email) {
        GenerateWebhookRequest payload = new GenerateWebhookRequest(name, regNo, email);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL, HttpMethod.POST, entity, GenerateWebhookResponse.class);

        return response.getBody();
    }

    public ResponseEntity<String> submitFinalQuery(String accessToken, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        FinalQueryRequest body = new FinalQueryRequest(finalQuery);
        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(body, headers);

        return restTemplate.postForEntity(TEST_WEBHOOK_URL, entity, String.class);
    }
}
