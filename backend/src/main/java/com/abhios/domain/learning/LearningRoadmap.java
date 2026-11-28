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
@Table(name = "learning_roadmaps")
public class LearningRoadmap {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "skill_id") private UUID skillId;
    @Column(nullable = false, length = 300) private String title;
    @Column(length = 4000) private String objective;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoadmapStatus status;
    @Column(name = "target_at") private LocalDate targetAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected LearningRoadmap() {}

    public LearningRoadmap(
            UUID id,
            UUID workspaceId,
            UUID skillId,
            String title,
            String objective,
            RoadmapStatus status,
            LocalDate targetAt,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.skillId = skillId;
        this.title = title;
        this.objective = objective;
        this.status = status;
        this.targetAt = targetAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getSkillId() { return skillId; }
    public String getTitle() { return title; }
    public String getObjective() { return objective; }
    public RoadmapStatus getStatus() { return status; }
    public LocalDate getTargetAt() { return targetAt; }
}
