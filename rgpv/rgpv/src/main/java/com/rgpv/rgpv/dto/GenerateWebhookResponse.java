package com.rgpv.rgpv.dto;

/**
 * Response mapping expected from generateWebhook endpoint.
 * Field names must match JSON keys returned by the API (e.g. "webhook", "accessToken").
 */
public record GenerateWebhookResponse(String webhook, String accessToken) {}
