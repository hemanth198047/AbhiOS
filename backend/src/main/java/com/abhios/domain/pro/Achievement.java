package com.abhios.domain.pro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "achievements")
public class Achievement {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(nullable = false, length = 300) private String title;
    @Column(length = 4000) private String description;
    @Column(length = 4000) private String evidence;
    @Column(name = "achieved_on", nullable = false) private LocalDate achievedOn;
    @Column(length = 64) private String category;
    @Column(name = "linked_project_id") private UUID linkedProjectId;
    @Column(name = "linked_goal_id") private UUID linkedGoalId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Achievement() {}

    public Achievement(
            UUID id,
            UUID workspaceId,
            UUID userId,
            String title,
            String description,
            String evidence,
            LocalDate achievedOn,
            String category,
            UUID linkedProjectId,
            UUID linkedGoalId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.evidence = evidence;
        this.achievedOn = achievedOn;
        this.category = category;
        this.linkedProjectId = linkedProjectId;
        this.linkedGoalId = linkedGoalId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getEvidence() { return evidence; }
    public LocalDate getAchievedOn() { return achievedOn; }
    public String getCategory() { return category; }
    public UUID getLinkedProjectId() { return linkedProjectId; }
    public UUID getLinkedGoalId() { return linkedGoalId; }
}
