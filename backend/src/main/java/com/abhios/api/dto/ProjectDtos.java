package com.abhios.api.dto;

import com.abhios.domain.project.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class ProjectDtos {
    private ProjectDtos() {}

    public record CreateProjectRequest(
            @NotBlank @Size(max = 200) String name, @Size(max = 2000) String description) {}

    public record UpdateProjectRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 2000) String description,
            ProjectStatus status) {}

    public record ProjectResponse(
            UUID id, UUID workspaceId, String name, String description, ProjectStatus status, Instant createdAt) {}
}
