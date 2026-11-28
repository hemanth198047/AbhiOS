package com.abhios.domain.lifedomain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LifeDomainRepository extends JpaRepository<LifeDomain, UUID> {
    List<LifeDomain> findByWorkspaceIdOrderBySortOrderAscNameAsc(UUID workspaceId);

    Optional<LifeDomain> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    long countByWorkspaceId(UUID workspaceId);
}
