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
@Table(name = "key_results")
public class KeyResult {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "goal_id", nullable = false)
    private UUID goalId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "target_value")
    private Double targetValue;

    @Column(name = "current_value")
    private Double currentValue;

    @Column(length = 64)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KeyResultStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected KeyResult() {}

    public KeyResult(
            UUID id,
            UUID workspaceId,
            UUID goalId,
            String title,
            Double targetValue,
            Double currentValue,
            String unit,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.goalId = goalId;
        this.title = title;
        this.targetValue = targetValue;
        this.currentValue = currentValue == null ? 0.0 : currentValue;
        this.unit = unit;
        this.status = KeyResultStatus.OPEN;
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

    public Double getTargetValue() {
        return targetValue;
    }

    public Double getCurrentValue() {
        return currentValue;
    }

    public String getUnit() {
        return unit;
    }

    public KeyResultStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(String title, Double targetValue, Double currentValue, String unit, KeyResultStatus status, Instant now) {
        this.title = title;
        this.targetValue = targetValue;
        this.currentValue = currentValue;
        this.unit = unit;
        if (status != null) {
            this.status = status;
        }
        this.updatedAt = now;
    }
}
