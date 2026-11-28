package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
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
            String category,
            BigDecimal amount,
            String unit,
            Instant dueAt,
            Instant recordedAt,
            Instant createdAt,
            Instant updatedAt) {}

    public record CreateLifeAreaItemRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 8000) String notes,
            String status,
            Boolean excludeFromAi,
            @Size(max = 64) String category,
            BigDecimal amount,
            @Size(max = 32) String unit,
            Instant dueAt,
            Instant recordedAt) {}

    public record UpdateLifeAreaItemRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 8000) String notes,
            @NotBlank String status,
            @NotNull Boolean excludeFromAi,
            @Size(max = 64) String category,
            BigDecimal amount,
            @Size(max = 32) String unit,
            Instant dueAt,
            Instant recordedAt) {}

    public record LifeAreaSummary(
            String area, long openCount, long doneCount, BigDecimal amountSum, String amountUnit) {}
}
