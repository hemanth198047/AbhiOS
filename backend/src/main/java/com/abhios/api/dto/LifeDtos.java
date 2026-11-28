package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class LifeDtos {
    private LifeDtos() {}

    public record LifeAreaItemResponse(
            UUID id,
            UUID workspaceId,
            String area,
            String title,
            String notes,
            String status,
            boolean excludeFromAi,
            Instant createdAt,
            Instant updatedAt) {}

    public record CreateLifeAreaItemRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 8000) String notes,
            String status,
            Boolean excludeFromAi) {}

    public record UpdateLifeAreaItemRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 8000) String notes,
            @NotBlank String status,
            @jakarta.validation.constraints.NotNull Boolean excludeFromAi) {}
}
