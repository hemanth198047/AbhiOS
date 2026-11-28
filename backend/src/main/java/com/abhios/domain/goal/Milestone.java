package com.abhios.domain.goal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "milestones")
public class Milestone {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "goal_id", nullable = false)
    private UUID goalId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MilestoneStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Milestone() {}

    public Milestone(UUID id, UUID workspaceId, UUID goalId, String title, Instant dueAt, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.goalId = goalId;
        this.title = title;
        this.dueAt = dueAt;
        this.status = MilestoneStatus.PENDING;
        this.createdAt = now;
        this.updatedAt = now;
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

    public String getTitle() {
        return title;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(String title, Instant dueAt, MilestoneStatus status, Instant now) {
        this.title = title;
        this.dueAt = dueAt;
        if (status != null && status != this.status) {
            this.status = status;
            this.completedAt = status == MilestoneStatus.COMPLETED ? now : null;
        }
        this.updatedAt = now;
    }
}
