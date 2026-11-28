package com.abhios.api.workspace;

import com.abhios.api.dto.WorkspaceDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.WorkspaceService;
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
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping
    public List<WorkspaceDtos.WorkspaceResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return workspaceService.listForUser(principal.getId());
    }

    @PostMapping
    public WorkspaceDtos.WorkspaceResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WorkspaceDtos.CreateWorkspaceRequest request) {
        return workspaceService.create(principal.getId(), request);
    }

    @GetMapping("/{workspaceId}")
    public WorkspaceDtos.WorkspaceResponse get(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return workspaceService.get(principal.getId(), workspaceId);
    }

    @PutMapping("/{workspaceId}")
    public WorkspaceDtos.WorkspaceResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody WorkspaceDtos.UpdateWorkspaceRequest request) {
        return workspaceService.update(principal.getId(), workspaceId, request);
    }
}
