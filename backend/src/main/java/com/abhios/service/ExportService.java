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
    private final GoalService goalService;
    private final NoteService noteService;
    private final ProService proService;
    private final GrowthService growthService;
    private final LearningService learningService;

    public ExportService(
            WorkspaceAccessService workspaceAccessService,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            TaskService taskService,
            GoalService goalService,
            NoteService noteService,
            ProService proService,
            GrowthService growthService,
            LearningService learningService) {
        this.workspaceAccessService = workspaceAccessService;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.taskService = taskService;
        this.goalService = goalService;
        this.noteService = noteService;
        this.proService = proService;
        this.growthService = growthService;
        this.learningService = learningService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> exportWorkspace(UUID userId, UUID workspaceId) {
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("exportedAt", Instant.now().toString());
        payload.put("format", "abhios-workspace-v2");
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
        payload.put("goals", goalService.list(userId, workspaceId));
        payload.put("notes", noteService.list(userId, workspaceId, null));
        payload.put("commitments", proService.listCommitments(userId, workspaceId));
        payload.put("decisions", proService.listDecisions(userId, workspaceId));
        payload.put("risks", proService.listRisks(userId, workspaceId));
        payload.put("values", growthService.listValues(userId, workspaceId));
        payload.put("skills", learningService.listSkills(userId, workspaceId));
        payload.put("learningRoadmaps", learningService.listRoadmaps(userId, workspaceId));
        return payload;
    }
}
