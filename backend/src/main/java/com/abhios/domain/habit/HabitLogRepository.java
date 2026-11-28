package com.abhios.domain.habit;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HabitLogRepository extends JpaRepository<HabitLog, UUID> {
    Optional<HabitLog> findByHabitIdAndLoggedOnAndWorkspaceId(UUID habitId, LocalDate loggedOn, UUID workspaceId);

    List<HabitLog> findByWorkspaceIdAndLoggedOn(UUID workspaceId, LocalDate loggedOn);

    long countByHabitIdAndWorkspaceIdAndCompletedTrueAndLoggedOnBetween(
            UUID habitId, UUID workspaceId, LocalDate start, LocalDate end);
}
