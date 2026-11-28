package com.abhios.domain.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "goal_task_links")
public class GoalTaskLink {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "goal_id", nullable = false)
    private UUID goalId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected GoalTaskLink() {}

    public GoalTaskLink(UUID id, UUID workspaceId, UUID goalId, UUID taskId, Instant createdAt) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.goalId = goalId;
        this.taskId = taskId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getGoalId() {
        return goalId;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
