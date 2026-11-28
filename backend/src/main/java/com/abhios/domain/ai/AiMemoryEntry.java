package com.abhios.domain.ai;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_memory_entries")
public class AiMemoryEntry {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 64)
    private String kind;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(nullable = false, length = 32)
    private String sensitivity;

    @Column(name = "source_ref", length = 300)
    private String sourceRef;

    @Column(name = "exclude_from_ai", nullable = false)
    private boolean excludeFromAi;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AiMemoryEntry() {}

    public AiMemoryEntry(
            UUID id,
            UUID userId,
            UUID workspaceId,
            String kind,
            String content,
            String sensitivity,
            String sourceRef,
            boolean excludeFromAi,
            Instant expiresAt,
            Instant now) {
        this.id = id;
        this.userId = userId;
        this.workspaceId = workspaceId;
        this.kind = kind;
        this.content = content;
        this.sensitivity = sensitivity;
        this.sourceRef = sourceRef;
        this.excludeFromAi = excludeFromAi;
        this.expiresAt = expiresAt;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getKind() {
        return kind;
    }

    public String getContent() {
        return content;
    }

    public String getSensitivity() {
        return sensitivity;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    public boolean isExcludeFromAi() {
        return excludeFromAi;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(
            String kind,
            String content,
            String sensitivity,
            String sourceRef,
            boolean excludeFromAi,
            Instant expiresAt,
            Instant now) {
        this.kind = kind;
        this.content = content;
        this.sensitivity = sensitivity;
        this.sourceRef = sourceRef;
        this.excludeFromAi = excludeFromAi;
        this.expiresAt = expiresAt;
        this.updatedAt = now;
    }
}
