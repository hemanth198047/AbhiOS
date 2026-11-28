package com.abhios.service;

import com.abhios.domain.project.ProjectRepository;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.workspace.Workspace;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExportService {

    private final WorkspaceAccessService workspaceAccessService;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TaskService taskService;

    public ExportService(
            WorkspaceAccessService workspaceAccessService,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            TaskService taskService) {
        this.workspaceAccessService = workspaceAccessService;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.taskService = taskService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> exportWorkspace(UUID userId, UUID workspaceId) {
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("exportedAt", Instant.now().toString());
        payload.put("format", "abhios-workspace-v1");
        payload.put(
                "workspace",
                Map.of(
                        "id", workspace.getId(),
                        "name", workspace.getName(),
                        "slug", workspace.getSlug(),
                        "description", workspace.getDescription() == null ? "" : workspace.getDescription(),
                        "color", workspace.getColor() == null ? "" : workspace.getColor()));
        payload.put(
                "projects",
                projectRepository.findByWorkspaceIdOrderByNameAsc(workspaceId).stream()
                        .map(p -> Map.of(
                                "id", p.getId(),
                                "name", p.getName(),
                                "description", p.getDescription() == null ? "" : p.getDescription(),
                                "status", p.getStatus().name()))
                        .toList());
        payload.put(
                "tasks",
                taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(workspaceId).stream()
                        .map(taskService::toResponse)
                        .toList());
        return payload;
    }
}
