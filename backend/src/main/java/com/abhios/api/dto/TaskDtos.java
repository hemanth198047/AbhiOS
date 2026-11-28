package com.abhios.api.dto;

import com.abhios.domain.task.TaskPriority;
import com.abhios.domain.task.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class TaskDtos {
    private TaskDtos() {}

    public record CreateTaskRequest(
            @NotBlank @Size(max = 500) String title,
            @Size(max = 4000) String notes,
            TaskPriority priority,
            Instant dueAt,
            UUID projectId) {}

    public record UpdateTaskRequest(
            @NotBlank @Size(max = 500) String title,
            @Size(max = 4000) String notes,
            TaskStatus status,
            TaskPriority priority,
            Instant dueAt,
            UUID projectId) {}

    public record TaskResponse(
            UUID id,
            UUID workspaceId,
            UUID projectId,
            String title,
            String notes,
            TaskStatus status,
            TaskPriority priority,
            Instant dueAt,
            Instant completedAt,
            Instant createdAt,
            Instant updatedAt) {}
}
