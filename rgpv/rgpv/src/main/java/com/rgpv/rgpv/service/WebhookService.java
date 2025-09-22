package com.rgpv.rgpv.service;

import com.rgpv.rgpv.dto.FinalQueryRequest;
import com.rgpv.rgpv.dto.GenerateWebhookRequest;
import com.rgpv.rgpv.dto.GenerateWebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class WebhookService {

    private final WebClient webClient;

    @Value("${app.generate-url}")
    private String generateUrl;

    @Value("${app.submit-url}")
    private String submitUrl;

    public WebhookService(WebClient webClient) {
        this.webClient = webClient;
    }

    public GenerateWebhookResponse generateWebhook(GenerateWebhookRequest req) {
        return webClient.post()
                .uri(generateUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block(Duration.ofSeconds(15));
    }

    public void submitFinalQuery(String accessToken, String finalQuery) {
        FinalQueryRequest body = new FinalQueryRequest(finalQuery);

        webClient.post()
                .uri(submitUrl)
                .header("Authorization", accessToken) // change to "Bearer " + accessToken if required by API
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .toBodilessEntity()
                .block(Duration.ofSeconds(15));
    }

    public String readFinalQueryFromResource() throws Exception {
        ClassPathResource res = new ClassPathResource("finalQuery.sql");
        try (InputStream is = res.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }
}
