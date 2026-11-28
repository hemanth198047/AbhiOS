package com.abhios.service;

import com.abhios.api.dto.ProjectDtos;
import com.abhios.domain.project.Project;
import com.abhios.domain.project.ProjectRepository;
import com.abhios.domain.project.ProjectStatus;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public ProjectService(ProjectRepository projectRepository, WorkspaceAccessService workspaceAccessService) {
        this.projectRepository = projectRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public ProjectDtos.ProjectResponse create(UUID userId, UUID workspaceId, ProjectDtos.CreateProjectRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Project project = new Project(UUID.randomUUID(), workspaceId, request.name().trim(), request.description(), now);
        projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectDtos.ProjectResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return projectRepository.findByWorkspaceIdOrderByNameAsc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProjectDtos.ProjectResponse update(
            UUID userId, UUID workspaceId, UUID projectId, ProjectDtos.UpdateProjectRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Project project = projectRepository
                .findByIdAndWorkspaceId(projectId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found"));
        project.update(
                request.name().trim(),
                request.description(),
                request.status() == null ? ProjectStatus.ACTIVE : request.status(),
                Instant.now());
        return toResponse(project);
    }

    private ProjectDtos.ProjectResponse toResponse(Project p) {
        return new ProjectDtos.ProjectResponse(
                p.getId(), p.getWorkspaceId(), p.getName(), p.getDescription(), p.getStatus(), p.getCreatedAt());
    }
}
