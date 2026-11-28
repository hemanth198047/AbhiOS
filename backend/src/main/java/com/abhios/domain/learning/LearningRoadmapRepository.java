package com.abhios.domain.learning;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, UUID> {
    List<LearningRoadmap> findByWorkspaceIdOrderByCreatedAtDesc(UUID workspaceId);
    Optional<LearningRoadmap> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
