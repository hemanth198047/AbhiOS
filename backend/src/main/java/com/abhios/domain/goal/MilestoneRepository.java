package com.abhios.domain.goal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MilestoneRepository extends JpaRepository<Milestone, UUID> {
    List<Milestone> findByGoalIdAndWorkspaceIdOrderByDueAtAscCreatedAtAsc(UUID goalId, UUID workspaceId);

    Optional<Milestone> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
