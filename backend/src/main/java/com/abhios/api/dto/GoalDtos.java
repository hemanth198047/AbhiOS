package com.abhios.api.dto;

import com.abhios.domain.goal.GoalMeasurementType;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.KeyResultStatus;
import com.abhios.domain.goal.MilestoneStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class GoalDtos {
    private GoalDtos() {}

    public record CreateLifeDomainRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 1000) String description,
            @Min(1) @Max(10) Integer importanceWeight) {}

    public record UpdateLifeDomainRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 1000) String description,
            @Min(1) @Max(10) Integer importanceWeight,
            Integer sortOrder) {}

    public record LifeDomainResponse(
            UUID id, UUID workspaceId, String name, String description, int importanceWeight, int sortOrder) {}

    public record CreateGoalRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 2000) String statement,
            @Size(max = 2000) String motivation,
            @Size(max = 64) String category,
            UUID lifeDomainId,
            GoalMeasurementType measurementType,
            Double baselineValue,
            Double targetValue,
            Double currentValue,
            @Size(max = 64) String unit,
            Instant startAt,
            Instant targetAt) {}

    public record UpdateGoalRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 2000) String statement,
            @Size(max = 2000) String motivation,
            @Size(max = 64) String category,
            UUID lifeDomainId,
            GoalStatus status,
            GoalMeasurementType measurementType,
            Double baselineValue,
            Double targetValue,
            Double currentValue,
            @Size(max = 64) String unit,
            Instant startAt,
            Instant targetAt) {}

    public record GoalResponse(
            UUID id,
            UUID workspaceId,
            UUID lifeDomainId,
            String title,
            String statement,
            String motivation,
            String category,
            GoalStatus status,
            GoalMeasurementType measurementType,
            Double baselineValue,
            Double targetValue,
            Double currentValue,
            String unit,
            Instant startAt,
            Instant targetAt,
            long linkedTaskCount,
            Instant updatedAt) {}

    public record CreateKeyResultRequest(
            @NotBlank @Size(max = 300) String title,
            Double targetValue,
            Double currentValue,
            @Size(max = 64) String unit) {}

    public record UpdateKeyResultRequest(
            @NotBlank @Size(max = 300) String title,
            Double targetValue,
            Double currentValue,
            @Size(max = 64) String unit,
            KeyResultStatus status) {}

    public record KeyResultResponse(
            UUID id,
            UUID workspaceId,
            UUID goalId,
            String title,
            Double targetValue,
            Double currentValue,
            String unit,
            KeyResultStatus status) {}

    public record CreateMilestoneRequest(
            @NotBlank @Size(max = 300) String title, Instant dueAt) {}

    public record UpdateMilestoneRequest(
            @NotBlank @Size(max = 300) String title, Instant dueAt, MilestoneStatus status) {}

    public record MilestoneResponse(
            UUID id,
            UUID workspaceId,
            UUID goalId,
            String title,
            Instant dueAt,
            Instant completedAt,
            MilestoneStatus status) {}

    public record LinkTaskRequest(UUID taskId) {}

    public record GoalTaskLinkResponse(UUID id, UUID goalId, UUID taskId, Instant createdAt) {}

    public record PriorityItem(
            TaskDtos.TaskResponse task, double score, List<String> reasons, List<UUID> linkedGoalIds) {}

    public record GoalAttentionItem(GoalResponse goal, String reason) {}
}
