package com.abhios.domain.ai;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AiMemoryEntryRepository extends JpaRepository<AiMemoryEntry, UUID> {
    List<AiMemoryEntry> findByWorkspaceIdAndUserIdOrderByUpdatedAtDesc(UUID workspaceId, UUID userId);

    Optional<AiMemoryEntry> findByIdAndWorkspaceIdAndUserId(UUID id, UUID workspaceId, UUID userId);

    @Query("""
            select m from AiMemoryEntry m
            where m.workspaceId = :workspaceId
              and m.userId = :userId
              and m.excludeFromAi = false
              and (m.expiresAt is null or m.expiresAt > :now)
            order by m.updatedAt desc
            """)
    List<AiMemoryEntry> findRetrievable(
            @Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId, @Param("now") Instant now);
}
