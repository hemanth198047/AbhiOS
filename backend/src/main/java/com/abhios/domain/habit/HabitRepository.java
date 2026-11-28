package com.abhios.domain.habit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HabitRepository extends JpaRepository<Habit, UUID> {
    List<Habit> findByWorkspaceIdAndActiveTrueOrderByTitleAsc(UUID workspaceId);

    List<Habit> findByWorkspaceIdOrderByTitleAsc(UUID workspaceId);

    Optional<Habit> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
