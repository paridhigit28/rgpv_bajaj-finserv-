package com.rgpv.rgpv.startup;

import com.rgpv.rgpv.dto.GenerateWebhookRequest;
import com.rgpv.rgpv.dto.GenerateWebhookResponse;
import com.rgpv.rgpv.service.WebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements ApplicationRunner {

    private final WebhookService webhookService;

    @Value("${app.name}")
    private String name;

    @Value("${app.regNo}")
    private String regNo;

    @Value("${app.email}")
    private String email;

    @Value("${app.autoSend:false}")
    private boolean autoSend;

    public StartupRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("=== Starting generateWebhook flow ===");
        GenerateWebhookResponse resp = webhookService.generateWebhook(
                new GenerateWebhookRequest(name, regNo, email)
        );

        if (resp == null) {
            System.err.println("No response from generateWebhook");
            return;
        }

        System.out.println("webhook: " + resp.webhook());
        System.out.println("accessToken: " + (resp.accessToken() == null ? "null" : "[RECEIVED length=" + resp.accessToken().length() + "]"));

        // decide which question - based on last two digits of regNo
        String digits = regNo.replaceAll("\\D+", "");
        String lastTwo = digits.length() >= 2 ? digits.substring(digits.length() - 2) : digits;
        int val;
        try {
            val = Integer.parseInt(lastTwo);
        } catch (NumberFormatException e) {
            val = 0;
        }
        System.out.println("Last two numeric digits of regNo: " + lastTwo + " -> " + (val % 2 == 0 ? "Even (Question 2)" : "Odd (Question 1)"));

        if (!autoSend) {
            System.out.println("autoSend is false. Please put your final SQL in src/main/resources/finalQuery.sql and set app.autoSend=true in application.yml to auto-submit.");
            return;
        }

        String finalQuery = webhookService.readFinalQueryFromResource();
        System.out.println("Read finalQuery.sql (first 200 chars): " + (finalQuery.length() > 200 ? finalQuery.substring(0, 200) + "..." : finalQuery));
        webhookService.submitFinalQuery(resp.accessToken(), finalQuery);
        System.out.println("Submitted final query to endpoint.");
        // exit to stop the app after submit
        System.exit(0);
    }
}
