package com.abhios.domain.calendar;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, UUID> {
    Optional<CalendarEvent> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    List<CalendarEvent> findByWorkspaceIdOrderByStartsAtAsc(UUID workspaceId);

    @Query("""
            select e from CalendarEvent e
            where e.workspaceId = :workspaceId
              and e.startsAt < :end
              and e.endsAt > :start
            order by e.startsAt asc
            """)
    List<CalendarEvent> findOverlapping(
            @Param("workspaceId") UUID workspaceId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("""
            select e from CalendarEvent e
            where e.workspaceId in :workspaceIds
              and e.startsAt < :end
              and e.endsAt > :start
            order by e.startsAt asc
            """)
    List<CalendarEvent> findOverlappingInWorkspaces(
            @Param("workspaceIds") List<UUID> workspaceIds,
            @Param("start") Instant start,
            @Param("end") Instant end);
}
