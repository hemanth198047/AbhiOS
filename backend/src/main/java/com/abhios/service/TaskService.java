package com.abhios.service;

import com.abhios.api.dto.TaskDtos;
import com.abhios.domain.project.ProjectRepository;
import com.abhios.domain.task.Task;
import com.abhios.domain.task.TaskPriority;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.task.TaskStatus;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public TaskDtos.TaskResponse create(UUID userId, UUID workspaceId, TaskDtos.CreateTaskRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        validateProject(workspaceId, request.projectId());
        Instant now = Instant.now();
        Task task = new Task(
                UUID.randomUUID(),
                workspaceId,
                request.projectId(),
                request.title().trim(),
                request.notes(),
                request.priority() == null ? TaskPriority.NONE : request.priority(),
                request.dueAt(),
                now);
        taskRepository.save(task);
        return toResponse(task);
    }

    @Transactional(readOnly = true)
    public List<TaskDtos.TaskResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskDtos.TaskResponse update(
            UUID userId, UUID workspaceId, UUID taskId, TaskDtos.UpdateTaskRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Task task = taskRepository
                .findByIdAndWorkspaceId(taskId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        validateProject(workspaceId, request.projectId());
        task.update(
                request.title().trim(),
                request.notes(),
                request.status() == null ? task.getStatus() : request.status(),
                request.priority() == null ? TaskPriority.NONE : request.priority(),
                request.projectId(),
                request.dueAt(),
                Instant.now());
        return toResponse(task);
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID taskId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Task task = taskRepository
                .findByIdAndWorkspaceId(taskId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public List<TaskDtos.TaskResponse> search(UUID userId, UUID workspaceId, String q) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return taskRepository.search(workspaceId, q.trim()).stream().map(this::toResponse).toList();
    }

    public TaskDtos.TaskResponse toResponse(Task t) {
        return new TaskDtos.TaskResponse(
                t.getId(),
                t.getWorkspaceId(),
                t.getProjectId(),
                t.getTitle(),
                t.getNotes(),
                t.getStatus(),
                t.getPriority(),
                t.getDueAt(),
                t.getCompletedAt(),
                t.getCreatedAt(),
                t.getUpdatedAt());
    }

    private void validateProject(UUID workspaceId, UUID projectId) {
        if (projectId == null) {
            return;
        }
        projectRepository
                .findByIdAndWorkspaceId(projectId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Project not in workspace"));
    }
}
