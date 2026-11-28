package com.abhios.integration;

import org.springframework.stereotype.Component;

/** Subscribe to a remote .ics / webcal feed URL — no OAuth required. */
@Component
public class IcsFeedIntegration implements IntegrationProvider {

    public static final String KEY = "ics-feed";

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String displayName() {
        return "Remote ICS / webcal feed";
    }

    @Override
    public String description() {
        return "Pull events from a public or private calendar feed URL (Google/Outlook ICS links work). No OAuth.";
    }

    @Override
    public boolean optional() {
        return true;
    }

    @Override
    public boolean localOnly() {
        return true;
    }
}
