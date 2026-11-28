package com.abhios.integration;

import org.springframework.stereotype.Component;

@Component
public class IcsCalendarIntegration implements IntegrationProvider {

    public static final String KEY = "ics-calendar";

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String displayName() {
        return "ICS calendar file";
    }

    @Override
    public String description() {
        return "Import and export workspace calendar as a standard .ics file (Google/Outlook compatible). No OAuth.";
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
