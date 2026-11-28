package com.abhios.domain.growth;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalValueRepository extends JpaRepository<PersonalValue, UUID> {
    List<PersonalValue> findByWorkspaceIdOrderByRankOrderAscNameAsc(UUID workspaceId);
    Optional<PersonalValue> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
    long countByWorkspaceId(UUID workspaceId);
}
