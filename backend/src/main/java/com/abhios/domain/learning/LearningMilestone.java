package com.abhios.domain.learning;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "learning_milestones")
public class LearningMilestone {
    @Id private UUID id;
    @Column(name = "roadmap_id", nullable = false) private UUID roadmapId;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 300) private String title;
    @Column(length = 2000) private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MilestoneStatus status;
    @Column(name = "due_at") private LocalDate dueAt;
    @Column(name = "completed_at") private Instant completedAt;
    @Column(name = "sort_order", nullable = false) private int sortOrder;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected LearningMilestone() {}

    public LearningMilestone(
            UUID id,
            UUID roadmapId,
            UUID workspaceId,
            String title,
            String description,
            MilestoneStatus status,
            LocalDate dueAt,
            int sortOrder,
            Instant now) {
        this.id = id;
        this.roadmapId = roadmapId;
        this.workspaceId = workspaceId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.dueAt = dueAt;
        this.sortOrder = sortOrder;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public UUID getRoadmapId() { return roadmapId; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public MilestoneStatus getStatus() { return status; }
    public LocalDate getDueAt() { return dueAt; }
    public Instant getCompletedAt() { return completedAt; }
    public int getSortOrder() { return sortOrder; }

    public void complete(Instant now) {
        this.status = MilestoneStatus.DONE;
        this.completedAt = now;
    }
}
