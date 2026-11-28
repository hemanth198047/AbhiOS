package com.abhios.domain.life;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LifeAreaItemRepository extends JpaRepository<LifeAreaItem, UUID> {
    List<LifeAreaItem> findByWorkspaceIdAndAreaOrderByUpdatedAtDesc(UUID workspaceId, LifeArea area);

    List<LifeAreaItem> findByWorkspaceIdOrderByUpdatedAtDesc(UUID workspaceId);

    Optional<LifeAreaItem> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
