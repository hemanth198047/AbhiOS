package com.abhios.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class GrowthDtos {
    private GrowthDtos() {}

    public record CreateValueRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 2000) String description,
            Integer rankOrder) {}

    public record UpdateValueRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 2000) String description,
            Integer rankOrder) {}

    public record ValueResponse(
            UUID id, UUID workspaceId, String name, String description, int rankOrder) {}

    public record CreateReflectionRequest(
            @NotBlank @Size(max = 2000) String situation,
            @Size(max = 1000) String triggerText,
            @Size(max = 200) String emotion,
            @Size(max = 2000) String behavior,
            @Size(max = 2000) String consequence,
            @Size(max = 2000) String alternativeResponse,
            @Size(max = 2000) String lesson,
            @Size(max = 2000) String futureIntention,
            Boolean excludeFromAi) {}

    public record ReflectionResponse(
            UUID id,
            UUID workspaceId,
            String situation,
            String triggerText,
            String emotion,
            String behavior,
            String consequence,
            String alternativeResponse,
            String lesson,
            String futureIntention,
            boolean excludeFromAi,
            Instant createdAt) {}

    public record WheelScoreInput(
            @NotBlank @Size(max = 120) String domainName, @Min(1) @Max(10) int score) {}

    public record CreateWheelRequest(
            LocalDate assessedOn,
            @Size(max = 2000) String notes,
            @NotEmpty @Valid List<WheelScoreInput> scores) {}

    public record WheelScoreResponse(UUID id, String domainName, int score) {}

    public record WheelAssessmentResponse(
            UUID id,
            UUID workspaceId,
            LocalDate assessedOn,
            String notes,
            Instant createdAt,
            List<WheelScoreResponse> scores,
            double averageScore) {}
}
