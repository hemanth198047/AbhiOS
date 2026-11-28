package com.abhios.api.calendar;

import com.abhios.api.dto.CalendarDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.CalendarService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/workspaces/{workspaceId}/calendar")
    public List<CalendarDtos.EventResponse> list(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        return calendarService.list(principal.getId(), workspaceId, start, end);
    }

    @PostMapping("/workspaces/{workspaceId}/calendar")
    public CalendarDtos.EventResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody CalendarDtos.CreateEventRequest request) {
        return calendarService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/workspaces/{workspaceId}/calendar/{eventId}")
    public CalendarDtos.EventResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID eventId,
            @Valid @RequestBody CalendarDtos.UpdateEventRequest request) {
        return calendarService.update(principal.getId(), workspaceId, eventId, request);
    }

    @DeleteMapping("/workspaces/{workspaceId}/calendar/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID eventId) {
        calendarService.delete(principal.getId(), workspaceId, eventId);
    }

    @GetMapping("/capacity")
    public CalendarDtos.CapacitySnapshot capacity(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) List<UUID> workspaceIds,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day) {
        return calendarService.capacity(principal.getId(), workspaceIds, day);
    }
}
