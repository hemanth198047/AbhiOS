package com.abhios.domain.pro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, UUID> {
    List<Meeting> findByWorkspaceIdOrderByStartsAtDescCreatedAtDesc(UUID workspaceId);
    Optional<Meeting> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
