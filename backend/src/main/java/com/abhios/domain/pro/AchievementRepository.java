package com.abhios.domain.pro;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementRepository extends JpaRepository<Achievement, UUID> {
    List<Achievement> findByWorkspaceIdAndUserIdOrderByAchievedOnDesc(UUID workspaceId, UUID userId);
}
