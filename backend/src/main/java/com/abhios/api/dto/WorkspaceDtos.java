package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class WorkspaceDtos {
    private WorkspaceDtos() {}

    public record CreateWorkspaceRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 1000) String description,
            @Size(max = 32) String color) {}

    public record UpdateWorkspaceRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 1000) String description,
            @Size(max = 32) String color,
            Boolean archived) {}

    public record WorkspaceResponse(
            UUID id,
            String name,
            String slug,
            String description,
            String color,
            boolean archived,
            Instant createdAt) {}
}
