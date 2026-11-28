package com.abhios.service;

import com.abhios.api.dto.JournalDtos;
import com.abhios.domain.journal.JournalEntry;
import com.abhios.domain.journal.JournalEntryRepository;
import com.abhios.domain.journal.JournalEntryType;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalService {

    private final JournalEntryRepository journalEntryRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public JournalService(JournalEntryRepository journalEntryRepository, WorkspaceAccessService workspaceAccessService) {
        this.journalEntryRepository = journalEntryRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public JournalDtos.JournalResponse create(UUID userId, UUID workspaceId, JournalDtos.CreateJournalRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        boolean exclude = request.excludeFromAi() == null || request.excludeFromAi();
        JournalEntry entry = new JournalEntry(
                UUID.randomUUID(),
                workspaceId,
                userId,
                request.entryType() == null ? JournalEntryType.FREEFORM : request.entryType(),
                request.title(),
                request.body().trim(),
                request.mood(),
                exclude,
                now);
        journalEntryRepository.save(entry);
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<JournalDtos.JournalResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        // Owner-only within workspace membership: never list another user's journals.
        return journalEntryRepository.findByWorkspaceIdAndUserIdOrderByCreatedAtDesc(workspaceId, userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public JournalDtos.JournalResponse update(
            UUID userId, UUID workspaceId, UUID entryId, JournalDtos.UpdateJournalRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        JournalEntry entry = journalEntryRepository
                .findByIdAndWorkspaceIdAndUserId(entryId, workspaceId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Journal entry not found"));
        entry.update(
                request.entryType(),
                request.title(),
                request.body().trim(),
                request.mood(),
                request.excludeFromAi() == null || request.excludeFromAi(),
                Instant.now());
        return toResponse(entry);
    }

    private JournalDtos.JournalResponse toResponse(JournalEntry e) {
        return new JournalDtos.JournalResponse(
                e.getId(),
                e.getWorkspaceId(),
                e.getEntryType(),
                e.getTitle(),
                e.getBody(),
                e.getMood(),
                e.isExcludeFromAi(),
                e.getCreatedAt());
    }
}
