package com.abhios.domain.growth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "wheel_assessments")
public class WheelAssessment {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(name = "assessed_on", nullable = false) private LocalDate assessedOn;
    @Column(length = 2000) private String notes;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected WheelAssessment() {}

    public WheelAssessment(UUID id, UUID workspaceId, UUID userId, LocalDate assessedOn, String notes, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.assessedOn = assessedOn;
        this.notes = notes;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getUserId() { return userId; }
    public LocalDate getAssessedOn() { return assessedOn; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}
