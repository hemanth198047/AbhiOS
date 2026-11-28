package com.abhios.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Optional Google Calendar OAuth connector. Disabled until client id/secret are configured.
 * Never couples to other Abhi* products.
 */
@Component
public class GoogleCalendarIntegration implements IntegrationProvider {

    public static final String KEY = "google-calendar";

    private final String clientId;
    private final String clientSecret;

    public GoogleCalendarIntegration(
            @Value("${abhios.integrations.google.client-id:}") String clientId,
            @Value("${abhios.integrations.google.client-secret:}") String clientSecret) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.clientSecret = clientSecret == null ? "" : clientSecret.trim();
    }

    public boolean credentialsConfigured() {
        return !clientId.isBlank() && !clientSecret.isBlank();
    }

    public String clientId() {
        return clientId;
    }

    public String clientSecret() {
        return clientSecret;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String displayName() {
        return "Google Calendar (OAuth)";
    }

    @Override
    public String description() {
        return credentialsConfigured()
                ? "Connect a Google Calendar with OAuth 2.0 and sync events into this workspace."
                : "Set ABHIOS_GOOGLE_CLIENT_ID and ABHIOS_GOOGLE_CLIENT_SECRET to enable Google Calendar OAuth.";
    }

    @Override
    public boolean optional() {
        return true;
    }

    @Override
    public boolean localOnly() {
        return false;
    }
}
