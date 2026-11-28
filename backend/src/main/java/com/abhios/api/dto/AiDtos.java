package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class AiDtos {
    private AiDtos() {}

    public record AiSettingsResponse(
            String profile,
            boolean autoSelect,
            String preferredProvider,
            String preferredModel,
            String ollamaBaseUrl,
            ResolvedModelResponse active,
            Instant updatedAt) {}

    public record UpdateAiSettingsRequest(
            @NotBlank String profile,
            @NotNull Boolean autoSelect,
            @Size(max = 64) String preferredProvider,
            @Size(max = 128) String preferredModel,
            @Size(max = 512) String ollamaBaseUrl) {}

    public record ResolvedModelResponse(
            String providerId, String modelId, String displayName, boolean paid, boolean local, String reason) {}

    public record FreeModelResponse(
            String id,
            String providerId,
            String displayName,
            String description,
            boolean requiresLocalRuntime,
            boolean available,
            boolean free,
            String availabilityNote) {}

    public record ModelsCatalogResponse(
            ResolvedModelResponse active, boolean ollamaReachable, List<FreeModelResponse> models) {}

    public record AssistRequest(
            @NotBlank @Size(max = 40) String kind, @Size(max = 8000) String input) {}

    public record AssistResponse(
            String provider, String model, boolean paid, String output) {}
}
