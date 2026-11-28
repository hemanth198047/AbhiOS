package com.abhios.domain.note;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "note_links")
public class NoteLink {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "source_note_id", nullable = false) private UUID sourceNoteId;
    @Column(name = "target_note_id", nullable = false) private UUID targetNoteId;
    @Column(name = "link_label", length = 120) private String linkLabel;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected NoteLink() {}

    public NoteLink(
            UUID id, UUID workspaceId, UUID sourceNoteId, UUID targetNoteId, String linkLabel, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.sourceNoteId = sourceNoteId;
        this.targetNoteId = targetNoteId;
        this.linkLabel = linkLabel;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getSourceNoteId() { return sourceNoteId; }
    public UUID getTargetNoteId() { return targetNoteId; }
    public String getLinkLabel() { return linkLabel; }
}
