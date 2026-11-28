package com.abhios.domain.learning;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "skills")
public class Skill {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 200) private String name;
    @Column(length = 120) private String category;
    @Column(length = 2000) private String description;
    @Column(name = "current_level", nullable = false) private int currentLevel;
    @Column(name = "target_level", nullable = false) private int targetLevel;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SkillStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Skill() {}

    public Skill(
            UUID id,
            UUID workspaceId,
            String name,
            String category,
            String description,
            int currentLevel,
            int targetLevel,
            SkillStatus status,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.category = category;
        this.description = description;
        this.currentLevel = clamp(currentLevel);
        this.targetLevel = clamp(targetLevel);
        this.status = status;
        this.createdAt = now;
        this.updatedAt = now;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(10, v));
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getCurrentLevel() { return currentLevel; }
    public int getTargetLevel() { return targetLevel; }
    public SkillStatus getStatus() { return status; }

    public void update(
            String name,
            String category,
            String description,
            int currentLevel,
            int targetLevel,
            SkillStatus status,
            Instant now) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.currentLevel = clamp(currentLevel);
        this.targetLevel = clamp(targetLevel);
        this.status = status;
        this.updatedAt = now;
    }
}
