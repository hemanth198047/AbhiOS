package com.abhios.api.pro;

import com.abhios.api.dto.ProDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.ProService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/commitments")
public class CommitmentController {

    private final ProService proService;

    public CommitmentController(ProService proService) {
        this.proService = proService;
    }

    @GetMapping
    public List<ProDtos.CommitmentResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return proService.listCommitments(principal.getId(), workspaceId);
    }

    @PostMapping
    public ProDtos.CommitmentResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody ProDtos.CreateCommitmentRequest request) {
        return proService.createCommitment(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{commitmentId}")
    public ProDtos.CommitmentResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID commitmentId,
            @Valid @RequestBody ProDtos.UpdateCommitmentRequest request) {
        return proService.updateCommitment(principal.getId(), workspaceId, commitmentId, request);
    }
}
