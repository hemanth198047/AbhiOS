package com.abhios.domain.note;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository extends JpaRepository<Note, UUID> {
    List<Note> findByWorkspaceIdOrderByPinnedDescUpdatedAtDesc(UUID workspaceId);

    Optional<Note> findByIdAndWorkspaceId(UUID id, UUID workspaceId);

    @Query(
            """
            select n from Note n
            where n.workspaceId = :workspaceId
              and (lower(n.title) like lower(concat('%', :q, '%'))
                   or lower(n.body) like lower(concat('%', :q, '%'))
                   or lower(coalesce(n.tags, '')) like lower(concat('%', :q, '%')))
            order by n.pinned desc, n.updatedAt desc
            """)
    List<Note> search(@Param("workspaceId") UUID workspaceId, @Param("q") String q);
}
