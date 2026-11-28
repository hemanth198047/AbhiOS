package com.abhios.domain.pro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskRepository extends JpaRepository<Risk, UUID> {
    List<Risk> findByWorkspaceIdOrderByCreatedAtDesc(UUID workspaceId);
    Optional<Risk> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
