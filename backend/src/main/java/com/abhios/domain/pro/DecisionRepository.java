package com.abhios.domain.pro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionRepository extends JpaRepository<Decision, UUID> {
    List<Decision> findByWorkspaceIdOrderByDecidedAtDescCreatedAtDesc(UUID workspaceId);
    Optional<Decision> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
