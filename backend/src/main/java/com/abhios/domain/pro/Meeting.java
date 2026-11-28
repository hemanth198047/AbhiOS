package com.abhios.domain.pro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "meetings")
public class Meeting {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(nullable = false, length = 300) private String title;
    @Column(length = 4000) private String objectives;
    @Column(length = 8000) private String agenda;
    @Column(length = 8000) private String notes;
    @Column(name = "location_or_link", length = 500) private String locationOrLink;
    @Column(name = "starts_at") private Instant startsAt;
    @Column(name = "ends_at") private Instant endsAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MeetingStatus status;
    @Column(name = "linked_calendar_event_id") private UUID linkedCalendarEventId;
    @Column(name = "linked_project_id") private UUID linkedProjectId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Meeting() {}

    public Meeting(
            UUID id,
            UUID workspaceId,
            String title,
            String objectives,
            String agenda,
            String notes,
            String locationOrLink,
            Instant startsAt,
            Instant endsAt,
            MeetingStatus status,
            UUID linkedCalendarEventId,
            UUID linkedProjectId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.objectives = objectives;
        this.agenda = agenda;
        this.notes = notes;
        this.locationOrLink = locationOrLink;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = status;
        this.linkedCalendarEventId = linkedCalendarEventId;
        this.linkedProjectId = linkedProjectId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getTitle() { return title; }
    public String getObjectives() { return objectives; }
    public String getAgenda() { return agenda; }
    public String getNotes() { return notes; }
    public String getLocationOrLink() { return locationOrLink; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public MeetingStatus getStatus() { return status; }
    public UUID getLinkedCalendarEventId() { return linkedCalendarEventId; }
    public UUID getLinkedProjectId() { return linkedProjectId; }

    public void update(
            String title,
            String objectives,
            String agenda,
            String notes,
            String locationOrLink,
            Instant startsAt,
            Instant endsAt,
            MeetingStatus status,
            UUID linkedCalendarEventId,
            UUID linkedProjectId,
            Instant now) {
        this.title = title;
        this.objectives = objectives;
        this.agenda = agenda;
        this.notes = notes;
        this.locationOrLink = locationOrLink;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = status;
        this.linkedCalendarEventId = linkedCalendarEventId;
        this.linkedProjectId = linkedProjectId;
        this.updatedAt = now;
    }
}
