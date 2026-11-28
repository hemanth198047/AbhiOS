package com.abhios.domain.pro;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommitmentRepository extends JpaRepository<Commitment, UUID> {
    List<Commitment> findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(UUID workspaceId);
    Optional<Commitment> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    List<Commitment> findByWorkspaceIdInAndDueAtBeforeAndStatusIn(
            Collection<UUID> workspaceIds, LocalDate before, Collection<CommitmentStatus> statuses);
}
