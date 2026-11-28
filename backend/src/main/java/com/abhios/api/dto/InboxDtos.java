package com.abhios.api.dto;

import com.abhios.domain.inbox.InboxStatus;
import com.abhios.domain.task.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class InboxDtos {
    private InboxDtos() {}

    public record CaptureRequest(
            @NotBlank @Size(max = 4000) String text, UUID workspaceId) {}

    public record ProcessRequest(
            @NotBlank String action, UUID workspaceId, String title, TaskPriority priority, Instant dueAt) {}

    public record InboxItemResponse(
            UUID id,
            UUID workspaceId,
            String rawText,
            String suggestedType,
            String suggestedTitle,
            Instant suggestedDueAt,
            TaskPriority suggestedPriority,
            InboxStatus status,
            String processedEntityType,
            UUID processedEntityId,
            Instant createdAt) {}
}
