package com.abhios.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Outlook / Microsoft Graph calendar OAuth connector. Requires Azure app credentials.
 */
@Component
public class OutlookCalendarIntegration implements IntegrationProvider {

    public static final String KEY = "outlook-calendar";

    private final String clientId;
    private final String clientSecret;
    private final String tenant;

    public OutlookCalendarIntegration(
            @Value("${abhios.integrations.outlook.client-id:}") String clientId,
            @Value("${abhios.integrations.outlook.client-secret:}") String clientSecret,
            @Value("${abhios.integrations.outlook.tenant:common}") String tenant) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.clientSecret = clientSecret == null ? "" : clientSecret.trim();
        this.tenant = tenant == null || tenant.isBlank() ? "common" : tenant.trim();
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

    public String tenant() {
        return tenant;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String displayName() {
        return "Outlook Calendar (OAuth)";
    }

    @Override
    public String description() {
        return credentialsConfigured()
                ? "Connect Outlook / Microsoft 365 calendar via OAuth and sync into this workspace."
                : "Set ABHIOS_OUTLOOK_CLIENT_ID and ABHIOS_OUTLOOK_CLIENT_SECRET to enable Outlook OAuth.";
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
