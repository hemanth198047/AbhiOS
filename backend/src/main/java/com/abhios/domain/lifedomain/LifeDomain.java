package com.abhios.domain.lifedomain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "life_domains")
public class LifeDomain {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "importance_weight", nullable = false)
    private int importanceWeight;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LifeDomain() {}

    public LifeDomain(
            UUID id, UUID workspaceId, String name, String description, int importanceWeight, int sortOrder, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.description = description;
        this.importanceWeight = clampWeight(importanceWeight);
        this.sortOrder = sortOrder;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getImportanceWeight() {
        return importanceWeight;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(String name, String description, int importanceWeight, int sortOrder, Instant now) {
        this.name = name;
        this.description = description;
        this.importanceWeight = clampWeight(importanceWeight);
        this.sortOrder = sortOrder;
        this.updatedAt = now;
    }

    private static int clampWeight(int weight) {
        return Math.max(1, Math.min(10, weight));
    }
}
