package com.abhios.domain.workspace;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workspaces")
public class Workspace {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 140)
    private String slug;

    @Column(length = 1000)
    private String description;

    @Column(length = 32)
    private String color;

    @Column(nullable = false)
    private boolean archived;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Workspace() {
    }

    public Workspace(UUID id, UUID ownerUserId, String name, String slug, String description, String color, Instant now) {
        this.id = id;
        this.ownerUserId = ownerUserId;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.color = color;
        this.archived = false;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void assignTenant(UUID tenantId, Instant now) {
        this.tenantId = tenantId;
        this.updatedAt = now;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }

    public String getColor() {
        return color;
    }

    public boolean isArchived() {
        return archived;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void rename(String name, String slug, Instant now) {
        this.name = name;
        this.slug = slug;
        this.updatedAt = now;
    }

    public void updateDescription(String description) {
        this.description = description;
        this.updatedAt = Instant.now();
    }

    public void updateDetails(String name, String description, String color, Instant now) {
        this.name = name;
        this.description = description;
        if (color != null && !color.isBlank()) {
            this.color = color;
        }
        this.updatedAt = now;
    }

    public void archive(Instant now) {
        this.archived = true;
        this.updatedAt = now;
    }
}
