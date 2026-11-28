package com.abhios.service;

import com.abhios.api.dto.CalendarDtos;
import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventRepository;
import com.abhios.domain.calendar.CalendarEventType;
import com.abhios.domain.calendar.Recurrence;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.task.TaskStatus;
import com.abhios.exception.ApiException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalendarService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final long DEFAULT_CAPACITY_MINUTES = 8 * 60;
    private static final int SERIES_OCCURRENCES = 12;

    private final CalendarEventRepository calendarEventRepository;
    private final TaskRepository taskRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public CalendarService(
            CalendarEventRepository calendarEventRepository,
            TaskRepository taskRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.calendarEventRepository = calendarEventRepository;
        this.taskRepository = taskRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public CalendarDtos.EventResponse create(UUID userId, UUID workspaceId, CalendarDtos.CreateEventRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        validateRange(request.startsAt(), request.endsAt());
        validateTask(workspaceId, request.linkedTaskId());
        Instant now = Instant.now();
        Recurrence recurrence = request.recurrence() == null ? Recurrence.NONE : request.recurrence();
        UUID seriesId = recurrence == Recurrence.NONE ? null : UUID.randomUUID();
        CalendarEvent first = new CalendarEvent(
                UUID.randomUUID(),
                workspaceId,
                request.title().trim(),
                request.notes(),
                request.startsAt(),
                request.endsAt(),
                Boolean.TRUE.equals(request.allDay()),
                request.eventType() == null ? CalendarEventType.EVENT : request.eventType(),
                request.linkedTaskId(),
                recurrence,
                seriesId,
                now);
        calendarEventRepository.save(first);

        if (recurrence != Recurrence.NONE) {
            Duration length = Duration.between(request.startsAt(), request.endsAt());
            Instant cursorStart = request.startsAt();
            for (int i = 1; i < SERIES_OCCURRENCES; i++) {
                cursorStart = advance(cursorStart, recurrence);
                Instant cursorEnd = cursorStart.plus(length);
                calendarEventRepository.save(new CalendarEvent(
                        UUID.randomUUID(),
                        workspaceId,
                        request.title().trim(),
                        request.notes(),
                        cursorStart,
                        cursorEnd,
                        Boolean.TRUE.equals(request.allDay()),
                        request.eventType() == null ? CalendarEventType.EVENT : request.eventType(),
                        request.linkedTaskId(),
                        recurrence,
                        seriesId,
                        now));
            }
        }
        return toResponse(first);
    }

    @Transactional(readOnly = true)
    public List<CalendarDtos.EventResponse> list(UUID userId, UUID workspaceId, Instant start, Instant end) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (start == null || end == null || !end.isAfter(start)) {
            LocalDate today = LocalDate.now(ZONE);
            start = today.atStartOfDay(ZONE).toInstant();
            end = today.plusDays(7).atStartOfDay(ZONE).toInstant();
        }
        return calendarEventRepository.findOverlapping(workspaceId, start, end).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CalendarDtos.EventResponse update(
            UUID userId, UUID workspaceId, UUID eventId, CalendarDtos.UpdateEventRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        validateRange(request.startsAt(), request.endsAt());
        validateTask(workspaceId, request.linkedTaskId());
        CalendarEvent event = calendarEventRepository
                .findByIdAndWorkspaceId(eventId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Calendar event not found"));
        event.update(
                request.title().trim(),
                request.notes(),
                request.startsAt(),
                request.endsAt(),
                Boolean.TRUE.equals(request.allDay()),
                request.eventType(),
                request.linkedTaskId(),
                request.recurrence(),
                Instant.now());
        return toResponse(event);
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID eventId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        CalendarEvent event = calendarEventRepository
                .findByIdAndWorkspaceId(eventId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Calendar event not found"));
        calendarEventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public CalendarDtos.CapacitySnapshot capacity(UUID userId, List<UUID> workspaceIds, LocalDate day) {
        List<UUID> allowed = workspaceAccessService.memberWorkspaceIds(userId);
        List<UUID> selected = (workspaceIds == null || workspaceIds.isEmpty())
                ? allowed
                : workspaceIds.stream().filter(allowed::contains).toList();
        if (selected.isEmpty()) {
            return new CalendarDtos.CapacitySnapshot(0, 0, false, "No workspaces selected", List.of());
        }
        LocalDate target = day == null ? LocalDate.now(ZONE) : day;
        Instant start = target.atStartOfDay(ZONE).toInstant();
        Instant end = target.plusDays(1).atStartOfDay(ZONE).toInstant();

        List<CalendarEvent> events = calendarEventRepository.findOverlappingInWorkspaces(selected, start, end);
        long scheduledMinutes = events.stream()
                .mapToLong(e -> Math.max(0, Duration.between(
                                e.getStartsAt().isBefore(start) ? start : e.getStartsAt(),
                                e.getEndsAt().isAfter(end) ? end : e.getEndsAt())
                        .toMinutes()))
                .sum();

        long openTasks = selected.stream()
                .mapToLong(ws -> taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(ws).stream()
                        .filter(t -> t.getStatus() != TaskStatus.DONE && t.getStatus() != TaskStatus.CANCELLED)
                        .count())
                .sum();

        List<CalendarDtos.ConflictInfo> conflicts = new ArrayList<>();
        for (int i = 0; i < events.size(); i++) {
            for (int j = i + 1; j < events.size(); j++) {
                CalendarEvent a = events.get(i);
                CalendarEvent b = events.get(j);
                if (a.getStartsAt().isBefore(b.getEndsAt()) && b.getStartsAt().isBefore(a.getEndsAt())) {
                    conflicts.add(new CalendarDtos.ConflictInfo(
                            b.getId(), b.getTitle(), b.getStartsAt(), b.getEndsAt()));
                }
            }
        }

        boolean overcommitted = scheduledMinutes > DEFAULT_CAPACITY_MINUTES || conflicts.size() > 0;
        String explanation;
        if (scheduledMinutes > DEFAULT_CAPACITY_MINUTES) {
            explanation = "Scheduled " + scheduledMinutes + " minutes against a default " + DEFAULT_CAPACITY_MINUTES
                    + "-minute working-day capacity.";
        } else if (!conflicts.isEmpty()) {
            explanation = "Detected " + conflicts.size() + " overlapping calendar block(s).";
        } else {
            explanation = "Within default capacity (" + scheduledMinutes + "/" + DEFAULT_CAPACITY_MINUTES + " minutes).";
        }

        return new CalendarDtos.CapacitySnapshot(scheduledMinutes, openTasks, overcommitted, explanation, conflicts);
    }

    public CalendarDtos.EventResponse toResponse(CalendarEvent e) {
        return new CalendarDtos.EventResponse(
                e.getId(),
                e.getWorkspaceId(),
                e.getTitle(),
                e.getNotes(),
                e.getStartsAt(),
                e.getEndsAt(),
                e.isAllDay(),
                e.getEventType(),
                e.getLinkedTaskId(),
                e.getRecurrence(),
                e.getSeriesId());
    }

    static Instant advance(Instant from, Recurrence recurrence) {
        ZonedDateTime zdt = from.atZone(ZoneOffset.UTC);
        return switch (recurrence) {
            case DAILY -> zdt.plusDays(1).toInstant();
            case WEEKLY -> zdt.plusWeeks(1).toInstant();
            case MONTHLY -> zdt.plusMonths(1).toInstant();
            default -> from;
        };
    }

    private void validateRange(Instant startsAt, Instant endsAt) {
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "endsAt must be after startsAt");
        }
    }

    private void validateTask(UUID workspaceId, UUID taskId) {
        if (taskId == null) {
            return;
        }
        taskRepository
                .findByIdAndWorkspaceId(taskId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Linked task not in workspace"));
    }
}
