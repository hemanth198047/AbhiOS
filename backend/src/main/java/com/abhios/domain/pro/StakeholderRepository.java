package com.abhios.domain.pro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StakeholderRepository extends JpaRepository<Stakeholder, UUID> {
    List<Stakeholder> findByWorkspaceIdOrderByNameAsc(UUID workspaceId);
    Optional<Stakeholder> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
