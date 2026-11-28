package com.abhios.api.goal;

import com.abhios.api.dto.GoalDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.LifeDomainService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/life-domains")
public class LifeDomainController {

    private final LifeDomainService lifeDomainService;

    public LifeDomainController(LifeDomainService lifeDomainService) {
        this.lifeDomainService = lifeDomainService;
    }

    @GetMapping
    public List<GoalDtos.LifeDomainResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return lifeDomainService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public GoalDtos.LifeDomainResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody GoalDtos.CreateLifeDomainRequest request) {
        return lifeDomainService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{domainId}")
    public GoalDtos.LifeDomainResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID domainId,
            @Valid @RequestBody GoalDtos.UpdateLifeDomainRequest request) {
        return lifeDomainService.update(principal.getId(), workspaceId, domainId, request);
    }

    @PostMapping("/seed-defaults")
    public List<GoalDtos.LifeDomainResponse> seedDefaults(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return lifeDomainService.seedDefaults(principal.getId(), workspaceId);
    }
}
