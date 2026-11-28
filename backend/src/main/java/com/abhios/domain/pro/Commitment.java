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
@Table(name = "commitments")
public class Commitment {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "promise_text", nullable = false, length = 2000) private String promiseText;
    @Column(name = "stakeholder_id") private UUID stakeholderId;
    @Column(length = 200) private String counterparty;
    @Column(name = "promised_at") private LocalDate promisedAt;
    @Column(name = "due_at") private LocalDate dueAt;
    @Column(name = "follow_up_at") private LocalDate followUpAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CommitmentStatus status;
    @Column(length = 2000) private String dependencies;
    @Column(length = 4000) private String evidence;
    @Column(length = 2000) private String outcome;
    @Column(name = "linked_project_id") private UUID linkedProjectId;
    @Column(name = "linked_task_id") private UUID linkedTaskId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Commitment() {}

    public Commitment(
            UUID id,
            UUID workspaceId,
            String promiseText,
            UUID stakeholderId,
            String counterparty,
            LocalDate promisedAt,
            LocalDate dueAt,
            LocalDate followUpAt,
            CommitmentStatus status,
            String dependencies,
            String evidence,
            UUID linkedProjectId,
            UUID linkedTaskId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.promiseText = promiseText;
        this.stakeholderId = stakeholderId;
        this.counterparty = counterparty;
        this.promisedAt = promisedAt;
        this.dueAt = dueAt;
        this.followUpAt = followUpAt;
        this.status = status;
        this.dependencies = dependencies;
        this.evidence = evidence;
        this.linkedProjectId = linkedProjectId;
        this.linkedTaskId = linkedTaskId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getPromiseText() { return promiseText; }
    public UUID getStakeholderId() { return stakeholderId; }
    public String getCounterparty() { return counterparty; }
    public LocalDate getPromisedAt() { return promisedAt; }
    public LocalDate getDueAt() { return dueAt; }
    public LocalDate getFollowUpAt() { return followUpAt; }
    public CommitmentStatus getStatus() { return status; }
    public String getDependencies() { return dependencies; }
    public String getEvidence() { return evidence; }
    public String getOutcome() { return outcome; }
    public UUID getLinkedProjectId() { return linkedProjectId; }
    public UUID getLinkedTaskId() { return linkedTaskId; }

    public void update(
            String promiseText,
            UUID stakeholderId,
            String counterparty,
            LocalDate promisedAt,
            LocalDate dueAt,
            LocalDate followUpAt,
            CommitmentStatus status,
            String dependencies,
            String evidence,
            String outcome,
            UUID linkedProjectId,
            UUID linkedTaskId,
            Instant now) {
        this.promiseText = promiseText;
        this.stakeholderId = stakeholderId;
        this.counterparty = counterparty;
        this.promisedAt = promisedAt;
        this.dueAt = dueAt;
        this.followUpAt = followUpAt;
        this.status = status;
        this.dependencies = dependencies;
        this.evidence = evidence;
        this.outcome = outcome;
        this.linkedProjectId = linkedProjectId;
        this.linkedTaskId = linkedTaskId;
        this.updatedAt = now;
    }
}
