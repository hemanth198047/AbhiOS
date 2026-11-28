package com.abhios.domain.growth;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WheelAssessmentRepository extends JpaRepository<WheelAssessment, UUID> {
    List<WheelAssessment> findByWorkspaceIdAndUserIdOrderByAssessedOnDesc(UUID workspaceId, UUID userId);
    Optional<WheelAssessment> findByIdAndWorkspaceIdAndUserId(UUID id, UUID workspaceId, UUID userId);
}
