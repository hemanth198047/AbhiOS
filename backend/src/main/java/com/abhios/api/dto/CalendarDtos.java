package com.abhios.api.dto;

import com.abhios.domain.calendar.CalendarEventType;
import com.abhios.domain.calendar.Recurrence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CalendarDtos {
    private CalendarDtos() {}

    public record CreateEventRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 2000) String notes,
            @NotNull Instant startsAt,
            @NotNull Instant endsAt,
            Boolean allDay,
            CalendarEventType eventType,
            UUID linkedTaskId,
            Recurrence recurrence) {}

    public record UpdateEventRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 2000) String notes,
            @NotNull Instant startsAt,
            @NotNull Instant endsAt,
            Boolean allDay,
            CalendarEventType eventType,
            UUID linkedTaskId,
            Recurrence recurrence) {}

    public record EventResponse(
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
            UUID seriesId) {}

    public record ConflictInfo(UUID eventId, String title, Instant startsAt, Instant endsAt) {}

    public record CapacitySnapshot(
            long scheduledMinutes,
            long openTaskCount,
            boolean overcommitted,
            String explanation,
            List<ConflictInfo> conflicts) {}
}
