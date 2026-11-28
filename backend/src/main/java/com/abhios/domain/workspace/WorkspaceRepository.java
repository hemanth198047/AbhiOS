package com.abhios.domain.workspace;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    Optional<Workspace> findByIdAndArchivedFalse(UUID id);

    List<Workspace> findByOwnerUserIdAndArchivedFalseOrderByNameAsc(UUID ownerUserId);
}
