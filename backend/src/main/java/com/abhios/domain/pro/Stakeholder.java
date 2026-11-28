package com.abhios.domain.pro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stakeholders")
public class Stakeholder {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 200) private String name;
    @Column(name = "role_title", length = 200) private String roleTitle;
    @Column(length = 200) private String organization;
    @Column(length = 2000) private String notes;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Stakeholder() {}

    public Stakeholder(
            UUID id, UUID workspaceId, String name, String roleTitle, String organization, String notes, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.roleTitle = roleTitle;
        this.organization = organization;
        this.notes = notes;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getName() { return name; }
    public String getRoleTitle() { return roleTitle; }
    public String getOrganization() { return organization; }
    public String getNotes() { return notes; }

    public void update(String name, String roleTitle, String organization, String notes, Instant now) {
        this.name = name;
        this.roleTitle = roleTitle;
        this.organization = organization;
        this.notes = notes;
        this.updatedAt = now;
    }
}
