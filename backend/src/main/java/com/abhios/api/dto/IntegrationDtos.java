package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public final class IntegrationDtos {
    private IntegrationDtos() {}

    public record ProviderInfo(
            String key,
            String displayName,
            String description,
            boolean optional,
            boolean localOnly,
            boolean enabled,
            UUID connectionId) {}

    public record SetEnabledRequest(@NotNull Boolean enabled) {}

    public record ImportIcsRequest(@NotBlank String ics) {}

    public record ImportResult(int imported, int skipped, List<String> warnings) {}

    public record SetFeedUrlRequest(@NotBlank String feedUrl) {}

    public record OAuthStartResponse(String providerKey, String authorizationUrl, boolean credentialsConfigured) {}

    public record SyncResult(int imported, String message) {}
}

