package com.abhios.api.journal;

import com.abhios.api.dto.JournalDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.JournalService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/journal")
public class JournalController {

    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @GetMapping
    public List<JournalDtos.JournalResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return journalService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public JournalDtos.JournalResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody JournalDtos.CreateJournalRequest request) {
        return journalService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{entryId}")
    public JournalDtos.JournalResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID entryId,
            @Valid @RequestBody JournalDtos.UpdateJournalRequest request) {
        return journalService.update(principal.getId(), workspaceId, entryId, request);
    }
}
