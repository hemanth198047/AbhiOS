package com.abhios.domain.goal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalTaskLinkRepository extends JpaRepository<GoalTaskLink, UUID> {
    List<GoalTaskLink> findByGoalIdAndWorkspaceId(UUID goalId, UUID workspaceId);

    List<GoalTaskLink> findByTaskIdAndWorkspaceId(UUID taskId, UUID workspaceId);

    List<GoalTaskLink> findByWorkspaceIdAndGoalIdIn(UUID workspaceId, Collection<UUID> goalIds);

    Optional<GoalTaskLink> findByGoalIdAndTaskIdAndWorkspaceId(UUID goalId, UUID taskId, UUID workspaceId);

    boolean existsByGoalIdAndTaskIdAndWorkspaceId(UUID goalId, UUID taskId, UUID workspaceId);

    long countByGoalIdAndWorkspaceId(UUID goalId, UUID workspaceId);
}
