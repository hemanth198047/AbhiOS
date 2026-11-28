package com.abhios.api.inbox;

import com.abhios.api.dto.InboxDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.InboxService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inbox")
public class InboxController {

    private final InboxService inboxService;

    public InboxController(InboxService inboxService) {
        this.inboxService = inboxService;
    }

    @GetMapping
    public List<InboxDtos.InboxItemResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return inboxService.listOpen(principal.getId());
    }

    @PostMapping
    public InboxDtos.InboxItemResponse capture(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody InboxDtos.CaptureRequest request) {
        return inboxService.capture(principal.getId(), request);
    }

    @PostMapping("/{itemId}/process")
    public InboxDtos.InboxItemResponse process(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID itemId,
            @Valid @RequestBody InboxDtos.ProcessRequest request) {
        return inboxService.process(principal.getId(), itemId, request);
    }
}
