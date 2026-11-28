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
@Table(name = "meeting_actions")
public class MeetingAction {
    @Id private UUID id;
    @Column(name = "meeting_id", nullable = false) private UUID meetingId;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 2000) private String description;
    @Column(name = "owner_name", length = 200) private String ownerName;
    @Column(name = "due_at") private LocalDate dueAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MeetingActionStatus status;
    @Column(name = "linked_commitment_id") private UUID linkedCommitmentId;
    @Column(name = "linked_task_id") private UUID linkedTaskId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected MeetingAction() {}

    public MeetingAction(
            UUID id,
            UUID meetingId,
            UUID workspaceId,
            String description,
            String ownerName,
            LocalDate dueAt,
            MeetingActionStatus status,
            Instant now) {
        this.id = id;
        this.meetingId = meetingId;
        this.workspaceId = workspaceId;
        this.description = description;
        this.ownerName = ownerName;
        this.dueAt = dueAt;
        this.status = status;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public UUID getMeetingId() { return meetingId; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getDescription() { return description; }
    public String getOwnerName() { return ownerName; }
    public LocalDate getDueAt() { return dueAt; }
    public MeetingActionStatus getStatus() { return status; }
    public UUID getLinkedCommitmentId() { return linkedCommitmentId; }
    public UUID getLinkedTaskId() { return linkedTaskId; }

    public void linkCommitment(UUID commitmentId) {
        this.linkedCommitmentId = commitmentId;
    }

    public void markDone() {
        this.status = MeetingActionStatus.DONE;
    }
}
