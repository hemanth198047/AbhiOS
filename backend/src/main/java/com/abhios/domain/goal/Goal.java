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
@Table(name = "goals")
public class Goal {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "life_domain_id")
    private UUID lifeDomainId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 2000)
    private String statement;

    @Column(length = 2000)
    private String motivation;

    @Column(nullable = false, length = 64)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GoalStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_type", nullable = false, length = 32)
    private GoalMeasurementType measurementType;

    @Column(name = "baseline_value")
    private Double baselineValue;

    @Column(name = "target_value")
    private Double targetValue;

    @Column(name = "current_value")
    private Double currentValue;

    @Column(length = 64)
    private String unit;

    @Column(name = "start_at")
    private Instant startAt;

    @Column(name = "target_at")
    private Instant targetAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Goal() {}

    public Goal(
            UUID id,
            UUID workspaceId,
            UUID lifeDomainId,
            String title,
            String statement,
            String motivation,
            String category,
            GoalMeasurementType measurementType,
            Double baselineValue,
            Double targetValue,
            Double currentValue,
            String unit,
            Instant startAt,
            Instant targetAt,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.lifeDomainId = lifeDomainId;
        this.title = title;
        this.statement = statement;
        this.motivation = motivation;
        this.category = category == null || category.isBlank() ? "GENERAL" : category;
        this.status = GoalStatus.ACTIVE;
        this.measurementType = measurementType == null ? GoalMeasurementType.QUALITATIVE : measurementType;
        this.baselineValue = baselineValue;
        this.targetValue = targetValue;
        this.currentValue = currentValue;
        this.unit = unit;
        this.startAt = startAt;
        this.targetAt = targetAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getLifeDomainId() {
        return lifeDomainId;
    }

    public String getTitle() {
        return title;
    }

    public String getStatement() {
        return statement;
    }

    public String getMotivation() {
        return motivation;
    }

    public String getCategory() {
        return category;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public GoalMeasurementType getMeasurementType() {
        return measurementType;
    }

    public Double getBaselineValue() {
        return baselineValue;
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

    public Instant getStartAt() {
        return startAt;
    }

    public Instant getTargetAt() {
        return targetAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(
            UUID lifeDomainId,
            String title,
            String statement,
            String motivation,
            String category,
            GoalStatus status,
            GoalMeasurementType measurementType,
            Double baselineValue,
            Double targetValue,
            Double currentValue,
            String unit,
            Instant startAt,
            Instant targetAt,
            Instant now) {
        this.lifeDomainId = lifeDomainId;
        this.title = title;
        this.statement = statement;
        this.motivation = motivation;
        this.category = category == null || category.isBlank() ? "GENERAL" : category;
        if (status != null) {
            this.status = status;
        }
        if (measurementType != null) {
            this.measurementType = measurementType;
        }
        this.baselineValue = baselineValue;
        this.targetValue = targetValue;
        this.currentValue = currentValue;
        this.unit = unit;
        this.startAt = startAt;
        this.targetAt = targetAt;
        this.updatedAt = now;
    }
}
