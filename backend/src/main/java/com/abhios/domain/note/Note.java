package com.abhios.domain.note;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notes")
public class Note {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(nullable = false, length = 300) private String title;
    @Column(nullable = false, length = 20000) private String body;
    @Enumerated(EnumType.STRING)
    @Column(name = "note_type", nullable = false, length = 32)
    private NoteType noteType;
    @Column(length = 1000) private String tags;
    @Column(nullable = false) private boolean pinned;
    @Column(name = "exclude_from_ai", nullable = false) private boolean excludeFromAi;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Note() {}

    public Note(
            UUID id,
            UUID workspaceId,
            UUID userId,
            String title,
            String body,
            NoteType noteType,
            String tags,
            boolean pinned,
            boolean excludeFromAi,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.title = title;
        this.body = body;
        this.noteType = noteType;
        this.tags = tags;
        this.pinned = pinned;
        this.excludeFromAi = excludeFromAi;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public NoteType getNoteType() { return noteType; }
    public String getTags() { return tags; }
    public boolean isPinned() { return pinned; }
    public boolean isExcludeFromAi() { return excludeFromAi; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(
            String title,
            String body,
            NoteType noteType,
            String tags,
            boolean pinned,
            boolean excludeFromAi,
            Instant now) {
        this.title = title;
        this.body = body;
        this.noteType = noteType;
        this.tags = tags;
        this.pinned = pinned;
        this.excludeFromAi = excludeFromAi;
        this.updatedAt = now;
    }
}
