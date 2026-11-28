package com.abhios.domain.growth;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BehavioralReflectionRepository extends JpaRepository<BehavioralReflection, UUID> {
    List<BehavioralReflection> findByWorkspaceIdAndUserIdOrderByCreatedAtDesc(UUID workspaceId, UUID userId);
}
