package com.abhios.domain.note;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteLinkRepository extends JpaRepository<NoteLink, UUID> {
    List<NoteLink> findByWorkspaceIdAndSourceNoteId(UUID workspaceId, UUID sourceNoteId);

    List<NoteLink> findByWorkspaceIdAndTargetNoteId(UUID workspaceId, UUID targetNoteId);

    Optional<NoteLink> findByWorkspaceIdAndSourceNoteIdAndTargetNoteId(
            UUID workspaceId, UUID sourceNoteId, UUID targetNoteId);
}
