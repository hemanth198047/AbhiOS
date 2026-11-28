package com.abhios.api.dto;

import com.abhios.domain.journal.JournalEntryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class JournalDtos {
    private JournalDtos() {}

    public record CreateJournalRequest(
            JournalEntryType entryType,
            @Size(max = 200) String title,
            @NotBlank @Size(max = 8000) String body,
            @Size(max = 32) String mood,
            Boolean excludeFromAi) {}

    public record UpdateJournalRequest(
            JournalEntryType entryType,
            @Size(max = 200) String title,
            @NotBlank @Size(max = 8000) String body,
            @Size(max = 32) String mood,
            Boolean excludeFromAi) {}

    public record JournalResponse(
            UUID id,
            UUID workspaceId,
            JournalEntryType entryType,
            String title,
            String body,
            String mood,
            boolean excludeFromAi,
            Instant createdAt) {}
}
