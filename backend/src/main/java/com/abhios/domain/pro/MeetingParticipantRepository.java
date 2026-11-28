package com.abhios.domain.pro;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingParticipantRepository extends JpaRepository<MeetingParticipant, UUID> {
    List<MeetingParticipant> findByMeetingIdAndWorkspaceIdOrderByDisplayNameAsc(UUID meetingId, UUID workspaceId);
}
