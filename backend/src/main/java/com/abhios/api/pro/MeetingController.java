package com.abhios.api.pro;

import com.abhios.api.dto.ProDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.MeetingService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/meetings")
public class MeetingController {

    private final MeetingService meetingService;

    public MeetingController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    @GetMapping
    public List<ProDtos.MeetingResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return meetingService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public ProDtos.MeetingResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody ProDtos.CreateMeetingRequest request) {
        return meetingService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{meetingId}")
    public ProDtos.MeetingResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID meetingId,
            @Valid @RequestBody ProDtos.UpdateMeetingRequest request) {
        return meetingService.update(principal.getId(), workspaceId, meetingId, request);
    }

    @PostMapping("/{meetingId}/actions")
    public ProDtos.MeetingActionResponse addAction(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID meetingId,
            @Valid @RequestBody ProDtos.CreateMeetingActionRequest request) {
        return meetingService.addAction(principal.getId(), workspaceId, meetingId, request);
    }
}
