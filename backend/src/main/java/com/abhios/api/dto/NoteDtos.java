package com.abhios.api.dto;

import com.abhios.domain.note.NoteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class NoteDtos {
    private NoteDtos() {}

    public record CreateNoteRequest(
            @NotBlank @Size(max = 300) String title,
            @NotBlank @Size(max = 20000) String body,
            NoteType noteType,
            @Size(max = 1000) String tags,
            Boolean pinned,
            Boolean excludeFromAi) {}

    public record UpdateNoteRequest(
            @NotBlank @Size(max = 300) String title,
            @NotBlank @Size(max = 20000) String body,
            NoteType noteType,
            @Size(max = 1000) String tags,
            Boolean pinned,
            Boolean excludeFromAi) {}

    public record CreateLinkRequest(UUID targetNoteId, @Size(max = 120) String linkLabel) {}

    public record NoteLinkResponse(UUID id, UUID sourceNoteId, UUID targetNoteId, String linkLabel) {}

    public record NoteResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String body,
            NoteType noteType,
            String tags,
            boolean pinned,
            boolean excludeFromAi,
            Instant createdAt,
            Instant updatedAt,
            List<NoteLinkResponse> links) {}
}
