package com.abhios.domain.goal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KeyResultRepository extends JpaRepository<KeyResult, UUID> {
    List<KeyResult> findByGoalIdAndWorkspaceIdOrderByCreatedAtAsc(UUID goalId, UUID workspaceId);

    Optional<KeyResult> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
