package com.abhios.domain.growth;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WheelScoreRepository extends JpaRepository<WheelScore, UUID> {
    List<WheelScore> findByAssessmentIdAndWorkspaceIdOrderByDomainNameAsc(UUID assessmentId, UUID workspaceId);
}
