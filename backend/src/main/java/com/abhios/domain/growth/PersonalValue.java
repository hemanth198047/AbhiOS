package com.abhios.domain.growth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "personal_values")
public class PersonalValue {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 120) private String name;
    @Column(length = 2000) private String description;
    @Column(name = "rank_order", nullable = false) private int rankOrder;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected PersonalValue() {}

    public PersonalValue(UUID id, UUID workspaceId, String name, String description, int rankOrder, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.description = description;
        this.rankOrder = rankOrder;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getRankOrder() { return rankOrder; }
    public void update(String name, String description, int rankOrder, Instant now) {
        this.name = name;
        this.description = description;
        this.rankOrder = rankOrder;
        this.updatedAt = now;
    }
}
