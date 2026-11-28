package com.abhios.domain.learning;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, UUID> {
    List<Skill> findByWorkspaceIdOrderByNameAsc(UUID workspaceId);
    Optional<Skill> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
