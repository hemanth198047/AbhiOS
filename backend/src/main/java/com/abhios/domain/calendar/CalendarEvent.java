package com.abhios.domain.calendar;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "calendar_events")
public class CalendarEvent {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 2000)
    private String notes;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(name = "all_day", nullable = false)
    private boolean allDay;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 32)
    private CalendarEventType eventType;

    @Column(name = "linked_task_id")
    private UUID linkedTaskId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Recurrence recurrence;

    @Column(name = "series_id")
    private UUID seriesId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CalendarEvent() {}

    public CalendarEvent(
            UUID id,
            UUID workspaceId,
            String title,
            String notes,
            Instant startsAt,
            Instant endsAt,
            boolean allDay,
            CalendarEventType eventType,
            UUID linkedTaskId,
            Instant now) {
        this(id, workspaceId, title, notes, startsAt, endsAt, allDay, eventType, linkedTaskId, Recurrence.NONE, null, now);
    }

    public CalendarEvent(
            UUID id,
            UUID workspaceId,
            String title,
            String notes,
            Instant startsAt,
            Instant endsAt,
            boolean allDay,
            CalendarEventType eventType,
            UUID linkedTaskId,
            Recurrence recurrence,
            UUID seriesId,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.notes = notes;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.allDay = allDay;
        this.eventType = eventType == null ? CalendarEventType.EVENT : eventType;
        this.linkedTaskId = linkedTaskId;
        this.recurrence = recurrence == null ? Recurrence.NONE : recurrence;
        this.seriesId = seriesId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public boolean isAllDay() {
        return allDay;
    }

    public CalendarEventType getEventType() {
        return eventType;
    }

    public UUID getLinkedTaskId() {
        return linkedTaskId;
    }

    public Recurrence getRecurrence() {
        return recurrence;
    }

    public UUID getSeriesId() {
        return seriesId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(
            String title,
            String notes,
            Instant startsAt,
            Instant endsAt,
            boolean allDay,
            CalendarEventType eventType,
            UUID linkedTaskId,
            Recurrence recurrence,
            Instant now) {
        this.title = title;
        this.notes = notes;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.allDay = allDay;
        if (eventType != null) {
            this.eventType = eventType;
        }
        this.linkedTaskId = linkedTaskId;
        if (recurrence != null) {
            this.recurrence = recurrence;
        }
        this.updatedAt = now;
    }
}
