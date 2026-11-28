package com.abhios.domain.learning;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashcardRepository extends JpaRepository<Flashcard, UUID> {
    List<Flashcard> findByWorkspaceIdOrderByDueOnAsc(UUID workspaceId);
    List<Flashcard> findByWorkspaceIdAndDueOnLessThanEqualOrderByDueOnAsc(UUID workspaceId, LocalDate dueOn);
    Optional<Flashcard> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
