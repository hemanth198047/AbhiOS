package com.abhios.domain.pro;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingActionRepository extends JpaRepository<MeetingAction, UUID> {
    List<MeetingAction> findByMeetingIdAndWorkspaceIdOrderByCreatedAtAsc(UUID meetingId, UUID workspaceId);
    Optional<MeetingAction> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
