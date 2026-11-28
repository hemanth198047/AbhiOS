package com.abhios.domain.pro;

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
@Table(name = "risks")
public class Risk {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 300) private String title;
    @Column(length = 4000) private String description;
    @Column(length = 64) private String category;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskLikelihood likelihood;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskImpact impact;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskStatus status;
    @Column(length = 4000) private String mitigation;
    @Column(name = "owner_name", length = 200) private String ownerName;
    @Column(name = "review_at") private LocalDate reviewAt;
    @Column(name = "linked_project_id") private UUID linkedProjectId;
    @Column(name = "linked_decision_id") private UUID linkedDecisionId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Risk() {}

    public Risk(
            UUID id,
            UUID workspaceId,
            String title,
            String description,
            String category,
            RiskLikelihood likelihood,
            RiskImpact impact,
            RiskStatus status,
            String mitigation,
            String ownerName,
            LocalDate reviewAt,
            UUID linkedProjectId,
            UUID linkedDecisionId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.likelihood = likelihood;
        this.impact = impact;
        this.status = status;
        this.mitigation = mitigation;
        this.ownerName = ownerName;
        this.reviewAt = reviewAt;
        this.linkedProjectId = linkedProjectId;
        this.linkedDecisionId = linkedDecisionId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public RiskLikelihood getLikelihood() { return likelihood; }
    public RiskImpact getImpact() { return impact; }
    public RiskStatus getStatus() { return status; }
    public String getMitigation() { return mitigation; }
    public String getOwnerName() { return ownerName; }
    public LocalDate getReviewAt() { return reviewAt; }
    public UUID getLinkedProjectId() { return linkedProjectId; }
    public UUID getLinkedDecisionId() { return linkedDecisionId; }
}
