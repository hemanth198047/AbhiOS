package com.abhios.api.workspace;

import com.abhios.api.dto.ProjectDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectDtos.ProjectResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return projectService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public ProjectDtos.ProjectResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody ProjectDtos.CreateProjectRequest request) {
        return projectService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{projectId}")
    public ProjectDtos.ProjectResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectDtos.UpdateProjectRequest request) {
        return projectService.update(principal.getId(), workspaceId, projectId, request);
    }
}
