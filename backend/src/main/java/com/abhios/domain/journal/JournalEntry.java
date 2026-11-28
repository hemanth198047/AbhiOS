package com.abhios.domain.journal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 32)
    private JournalEntryType entryType;

    @Column(length = 200)
    private String title;

    @Column(nullable = false, length = 8000)
    private String body;

    @Column(length = 32)
    private String mood;

    @Column(name = "exclude_from_ai", nullable = false)
    private boolean excludeFromAi;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected JournalEntry() {}

    public JournalEntry(
            UUID id,
            UUID workspaceId,
            UUID userId,
            JournalEntryType entryType,
            String title,
            String body,
            String mood,
            boolean excludeFromAi,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.entryType = entryType == null ? JournalEntryType.FREEFORM : entryType;
        this.title = title;
        this.body = body;
        this.mood = mood;
        this.excludeFromAi = excludeFromAi;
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

    public JournalEntryType getEntryType() {
        return entryType;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getMood() {
        return mood;
    }

    public boolean isExcludeFromAi() {
        return excludeFromAi;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(JournalEntryType entryType, String title, String body, String mood, boolean excludeFromAi, Instant now) {
        if (entryType != null) {
            this.entryType = entryType;
        }
        this.title = title;
        this.body = body;
        this.mood = mood;
        this.excludeFromAi = excludeFromAi;
        this.updatedAt = now;
    }
}
