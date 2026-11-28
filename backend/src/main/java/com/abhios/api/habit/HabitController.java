package com.abhios.api.habit;

import com.abhios.api.dto.HabitDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.HabitService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping
    public List<HabitDtos.HabitResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return habitService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public HabitDtos.HabitResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody HabitDtos.CreateHabitRequest request) {
        return habitService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{habitId}")
    public HabitDtos.HabitResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID habitId,
            @Valid @RequestBody HabitDtos.UpdateHabitRequest request) {
        return habitService.update(principal.getId(), workspaceId, habitId, request);
    }

    @PostMapping("/{habitId}/logs")
    public HabitDtos.HabitLogResponse log(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID habitId,
            @Valid @RequestBody HabitDtos.LogHabitRequest request) {
        return habitService.log(principal.getId(), workspaceId, habitId, request);
    }

    @GetMapping("/logs/today")
    public List<HabitDtos.HabitLogResponse> todayLogs(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return habitService.todayLogs(principal.getId(), workspaceId);
    }
}
