package com.abhios.domain.inbox;

import com.abhios.domain.task.TaskPriority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox_items")
public class InboxItem {

    @Id
    private UUID id;

    @Column(name = "workspace_id")
    private UUID workspaceId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "raw_text", nullable = false, length = 4000)
    private String rawText;

    @Column(name = "suggested_type", length = 32)
    private String suggestedType;

    @Column(name = "suggested_title", length = 500)
    private String suggestedTitle;

    @Column(name = "suggested_due_at")
    private Instant suggestedDueAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "suggested_priority", length = 16)
    private TaskPriority suggestedPriority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private InboxStatus status;

    @Column(name = "processed_entity_type", length = 32)
    private String processedEntityType;

    @Column(name = "processed_entity_id")
    private UUID processedEntityId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InboxItem() {
    }

    public InboxItem(
            UUID id,
            UUID userId,
            UUID workspaceId,
            String rawText,
            String suggestedType,
            String suggestedTitle,
            Instant suggestedDueAt,
            TaskPriority suggestedPriority,
            Instant now) {
        this.id = id;
        this.userId = userId;
        this.workspaceId = workspaceId;
        this.rawText = rawText;
        this.suggestedType = suggestedType;
        this.suggestedTitle = suggestedTitle;
        this.suggestedDueAt = suggestedDueAt;
        this.suggestedPriority = suggestedPriority;
        this.status = InboxStatus.OPEN;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRawText() {
        return rawText;
    }

    public String getSuggestedType() {
        return suggestedType;
    }

    public String getSuggestedTitle() {
        return suggestedTitle;
    }

    public Instant getSuggestedDueAt() {
        return suggestedDueAt;
    }

    public TaskPriority getSuggestedPriority() {
        return suggestedPriority;
    }

    public InboxStatus getStatus() {
        return status;
    }

    public String getProcessedEntityType() {
        return processedEntityType;
    }

    public UUID getProcessedEntityId() {
        return processedEntityId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void markProcessed(String entityType, UUID entityId, Instant now) {
        this.status = InboxStatus.PROCESSED;
        this.processedEntityType = entityType;
        this.processedEntityId = entityId;
        this.updatedAt = now;
    }

    public void trash(Instant now) {
        this.status = InboxStatus.TRASHED;
        this.updatedAt = now;
    }
}
