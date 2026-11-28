package com.abhios.service;

import com.abhios.api.dto.TaskDtos;
import com.abhios.domain.project.ProjectRepository;
import com.abhios.domain.task.Recurrence;
import com.abhios.domain.task.Task;
import com.abhios.domain.task.TaskPriority;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.task.TaskStatus;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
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
        validateParent(workspaceId, request.parentTaskId());
        Instant now = Instant.now();
        Task task = new Task(
                UUID.randomUUID(),
                workspaceId,
                request.projectId(),
                request.parentTaskId(),
                request.title().trim(),
                request.notes(),
                request.priority() == null ? TaskPriority.NONE : request.priority(),
                request.dueAt(),
                request.recurrence() == null ? Recurrence.NONE : request.recurrence(),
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
        TaskStatus previous = task.getStatus();
        Instant now = Instant.now();
        task.update(
                request.title().trim(),
                request.notes(),
                request.status() == null ? task.getStatus() : request.status(),
                request.priority() == null ? TaskPriority.NONE : request.priority(),
                request.projectId(),
                request.dueAt(),
                request.recurrence(),
                now);
        if (previous != TaskStatus.DONE
                && task.getStatus() == TaskStatus.DONE
                && task.getRecurrence() != null
                && task.getRecurrence() != Recurrence.NONE) {
            spawnNextOccurrence(task, now);
        }
        return toResponse(task);
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID taskId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Task task = taskRepository
                .findByIdAndWorkspaceId(taskId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(workspaceId).stream()
                .filter(t -> taskId.equals(t.getParentTaskId()))
                .forEach(taskRepository::delete);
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
                t.getParentTaskId(),
                t.getTitle(),
                t.getNotes(),
                t.getStatus(),
                t.getPriority(),
                t.getRecurrence(),
                t.getDueAt(),
                t.getCompletedAt(),
                t.getCreatedAt(),
                t.getUpdatedAt());
    }

    private void spawnNextOccurrence(Task completed, Instant now) {
        Instant base = completed.getDueAt() != null ? completed.getDueAt() : now;
        Instant nextDue = advance(base, completed.getRecurrence());
        Task next = new Task(
                UUID.randomUUID(),
                completed.getWorkspaceId(),
                completed.getProjectId(),
                completed.getParentTaskId(),
                completed.getTitle(),
                completed.getNotes(),
                completed.getPriority(),
                nextDue,
                completed.getRecurrence(),
                now);
        taskRepository.save(next);
    }

    static Instant advance(Instant from, Recurrence recurrence) {
        ZonedDateTime zdt = from.atZone(ZoneOffset.UTC);
        return switch (recurrence) {
            case DAILY -> zdt.plusDays(1).toInstant();
            case WEEKLY -> zdt.plusWeeks(1).toInstant();
            case MONTHLY -> zdt.plusMonths(1).toInstant();
            default -> from;
        };
    }

    private void validateProject(UUID workspaceId, UUID projectId) {
        if (projectId == null) {
            return;
        }
        projectRepository
                .findByIdAndWorkspaceId(projectId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Project not in workspace"));
    }

    private void validateParent(UUID workspaceId, UUID parentTaskId) {
        if (parentTaskId == null) {
            return;
        }
        Task parent = taskRepository
                .findByIdAndWorkspaceId(parentTaskId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Parent task not in workspace"));
        if (parent.getParentTaskId() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Subtasks cannot nest further");
        }
    }
}
