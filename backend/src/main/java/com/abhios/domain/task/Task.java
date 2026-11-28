package com.abhios.domain.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "parent_task_id")
    private UUID parentTaskId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 4000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TaskPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Recurrence recurrence;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Task() {}

    public Task(
            UUID id,
            UUID workspaceId,
            UUID projectId,
            UUID parentTaskId,
            String title,
            String notes,
            TaskPriority priority,
            Instant dueAt,
            Recurrence recurrence,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.projectId = projectId;
        this.parentTaskId = parentTaskId;
        this.title = title;
        this.notes = notes;
        this.status = TaskStatus.TODO;
        this.priority = priority == null ? TaskPriority.NONE : priority;
        this.recurrence = recurrence == null ? Recurrence.NONE : recurrence;
        this.dueAt = dueAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getParentTaskId() {
        return parentTaskId;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public Recurrence getRecurrence() {
        return recurrence;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(
            String title,
            String notes,
            TaskStatus status,
            TaskPriority priority,
            UUID projectId,
            Instant dueAt,
            Recurrence recurrence,
            Instant now) {
        this.title = title;
        this.notes = notes;
        this.priority = priority == null ? TaskPriority.NONE : priority;
        this.projectId = projectId;
        this.dueAt = dueAt;
        if (recurrence != null) {
            this.recurrence = recurrence;
        }
        if (status != null && status != this.status) {
            this.status = status;
            if (status == TaskStatus.DONE) {
                this.completedAt = now;
            } else {
                this.completedAt = null;
            }
        }
        this.updatedAt = now;
    }
}
