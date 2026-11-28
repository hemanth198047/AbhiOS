package com.abhios.domain.life;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "life_area_items")
public class LifeAreaItem {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LifeArea area;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LifeAreaItemStatus status;

    @Column(name = "exclude_from_ai", nullable = false)
    private boolean excludeFromAi;

    @Column(length = 64)
    private String category;

    @Column(precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(length = 32)
    private String unit;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "recorded_at")
    private Instant recordedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LifeAreaItem() {}

    public LifeAreaItem(
            UUID id,
            UUID workspaceId,
            LifeArea area,
            String title,
            String notes,
            LifeAreaItemStatus status,
            boolean excludeFromAi,
            String category,
            BigDecimal amount,
            String unit,
            Instant dueAt,
            Instant recordedAt,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.area = area;
        this.title = title;
        this.notes = notes;
        this.status = status;
        this.excludeFromAi = excludeFromAi;
        this.category = category;
        this.amount = amount;
        this.unit = unit;
        this.dueAt = dueAt;
        this.recordedAt = recordedAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public LifeArea getArea() {
        return area;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public LifeAreaItemStatus getStatus() {
        return status;
    }

    public boolean isExcludeFromAi() {
        return excludeFromAi;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getUnit() {
        return unit;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getRecordedAt() {
        return recordedAt;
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
            LifeAreaItemStatus status,
            boolean excludeFromAi,
            String category,
            BigDecimal amount,
            String unit,
            Instant dueAt,
            Instant recordedAt,
            Instant now) {
        this.title = title;
        this.notes = notes;
        this.status = status;
        this.excludeFromAi = excludeFromAi;
        this.category = category;
        this.amount = amount;
        this.unit = unit;
        this.dueAt = dueAt;
        this.recordedAt = recordedAt;
        this.updatedAt = now;
    }
}
