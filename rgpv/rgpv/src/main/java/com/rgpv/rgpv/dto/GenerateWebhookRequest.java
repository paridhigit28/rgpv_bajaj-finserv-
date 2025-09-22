package com.rgpv.rgpv.dto;

/**
 * Record used to send the generateWebhook request
 */
public record GenerateWebhookRequest(String name, String regNo, String email) {}
