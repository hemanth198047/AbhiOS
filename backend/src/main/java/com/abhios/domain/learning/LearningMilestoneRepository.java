package com.abhios.domain.learning;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningMilestoneRepository extends JpaRepository<LearningMilestone, UUID> {
    List<LearningMilestone> findByRoadmapIdAndWorkspaceIdOrderBySortOrderAsc(UUID roadmapId, UUID workspaceId);
    Optional<LearningMilestone> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
    long countByRoadmapIdAndWorkspaceId(UUID roadmapId, UUID workspaceId);
}
