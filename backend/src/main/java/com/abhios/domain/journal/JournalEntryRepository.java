package com.abhios.domain.journal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    List<JournalEntry> findByWorkspaceIdAndUserIdOrderByCreatedAtDesc(UUID workspaceId, UUID userId);

    Optional<JournalEntry> findByIdAndWorkspaceIdAndUserId(UUID id, UUID workspaceId, UUID userId);
}
