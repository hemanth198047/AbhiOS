package com.abhios.domain.pro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "meeting_participants")
public class MeetingParticipant {
    @Id private UUID id;
    @Column(name = "meeting_id", nullable = false) private UUID meetingId;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "stakeholder_id") private UUID stakeholderId;
    @Column(name = "display_name", nullable = false, length = 200) private String displayName;
    @Column(name = "role_in_meeting", length = 120) private String roleInMeeting;

    protected MeetingParticipant() {}

    public MeetingParticipant(
            UUID id, UUID meetingId, UUID workspaceId, UUID stakeholderId, String displayName, String roleInMeeting) {
        this.id = id;
        this.meetingId = meetingId;
        this.workspaceId = workspaceId;
        this.stakeholderId = stakeholderId;
        this.displayName = displayName;
        this.roleInMeeting = roleInMeeting;
    }

    public UUID getId() { return id; }
    public UUID getMeetingId() { return meetingId; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getStakeholderId() { return stakeholderId; }
    public String getDisplayName() { return displayName; }
    public String getRoleInMeeting() { return roleInMeeting; }
}
