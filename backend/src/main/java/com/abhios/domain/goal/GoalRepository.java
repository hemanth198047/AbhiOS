package com.abhios.domain.goal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalRepository extends JpaRepository<Goal, UUID> {
    List<Goal> findByWorkspaceIdOrderByUpdatedAtDesc(UUID workspaceId);

    Optional<Goal> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    List<Goal> findByWorkspaceIdInAndStatus(Collection<UUID> workspaceIds, GoalStatus status);

    List<Goal> findByWorkspaceIdAndStatus(UUID workspaceId, GoalStatus status);
}
