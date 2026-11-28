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
@Table(name = "decisions")
public class Decision {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 300) private String title;
    @Column(name = "context_text", length = 4000) private String contextText;
    @Column(length = 4000) private String problem;
    @Column(length = 4000) private String objectives;
    @Column(name = "options_text", length = 4000) private String optionsText;
    @Column(name = "constraints_text", length = 4000) private String constraintsText;
    @Column(length = 4000) private String tradeoffs;
    @Column(length = 4000) private String rationale;
    @Column(length = 4000) private String consequences;
    @Column(length = 4000) private String risks;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DecisionStatus status;
    @Column(name = "decided_at") private LocalDate decidedAt;
    @Column(name = "follow_up_at") private LocalDate followUpAt;
    @Column(name = "linked_project_id") private UUID linkedProjectId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Decision() {}

    public Decision(
            UUID id,
            UUID workspaceId,
            String title,
            String contextText,
            String problem,
            String objectives,
            String optionsText,
            String constraintsText,
            String tradeoffs,
            String rationale,
            String consequences,
            String risks,
            DecisionStatus status,
            LocalDate decidedAt,
            LocalDate followUpAt,
            UUID linkedProjectId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.contextText = contextText;
        this.problem = problem;
        this.objectives = objectives;
        this.optionsText = optionsText;
        this.constraintsText = constraintsText;
        this.tradeoffs = tradeoffs;
        this.rationale = rationale;
        this.consequences = consequences;
        this.risks = risks;
        this.status = status;
        this.decidedAt = decidedAt;
        this.followUpAt = followUpAt;
        this.linkedProjectId = linkedProjectId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getTitle() { return title; }
    public String getContextText() { return contextText; }
    public String getProblem() { return problem; }
    public String getObjectives() { return objectives; }
    public String getOptionsText() { return optionsText; }
    public String getConstraintsText() { return constraintsText; }
    public String getTradeoffs() { return tradeoffs; }
    public String getRationale() { return rationale; }
    public String getConsequences() { return consequences; }
    public String getRisks() { return risks; }
    public DecisionStatus getStatus() { return status; }
    public LocalDate getDecidedAt() { return decidedAt; }
    public LocalDate getFollowUpAt() { return followUpAt; }
    public UUID getLinkedProjectId() { return linkedProjectId; }

    public void update(
            String title,
            String contextText,
            String problem,
            String objectives,
            String optionsText,
            String constraintsText,
            String tradeoffs,
            String rationale,
            String consequences,
            String risks,
            DecisionStatus status,
            LocalDate decidedAt,
            LocalDate followUpAt,
            UUID linkedProjectId,
            Instant now) {
        this.title = title;
        this.contextText = contextText;
        this.problem = problem;
        this.objectives = objectives;
        this.optionsText = optionsText;
        this.constraintsText = constraintsText;
        this.tradeoffs = tradeoffs;
        this.rationale = rationale;
        this.consequences = consequences;
        this.risks = risks;
        this.status = status;
        this.decidedAt = decidedAt;
        this.followUpAt = followUpAt;
        this.linkedProjectId = linkedProjectId;
        this.updatedAt = now;
    }
}
