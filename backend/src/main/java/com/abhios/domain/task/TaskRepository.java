package com.abhios.domain.task;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(UUID workspaceId);

    Optional<Task> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Query("""
            select t from Task t
            where t.workspaceId in :workspaceIds
              and t.status not in (com.abhios.domain.task.TaskStatus.DONE, com.abhios.domain.task.TaskStatus.CANCELLED)
              and t.dueAt is not null
              and t.dueAt < :now
            order by t.dueAt asc
            """)
    List<Task> findOverdue(@Param("workspaceIds") List<UUID> workspaceIds, @Param("now") Instant now);

    @Query("""
            select t from Task t
            where t.workspaceId in :workspaceIds
              and t.status not in (com.abhios.domain.task.TaskStatus.DONE, com.abhios.domain.task.TaskStatus.CANCELLED)
              and t.dueAt is not null
              and t.dueAt >= :start
              and t.dueAt < :end
            order by t.dueAt asc, t.priority desc
            """)
    List<Task> findDueBetween(
            @Param("workspaceIds") List<UUID> workspaceIds,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("""
            select t from Task t
            where t.workspaceId = :workspaceId
              and (
                lower(t.title) like lower(concat('%', :q, '%'))
                or lower(coalesce(t.notes, '')) like lower(concat('%', :q, '%'))
              )
            order by t.updatedAt desc
            """)
    List<Task> search(@Param("workspaceId") UUID workspaceId, @Param("q") String q);
}
