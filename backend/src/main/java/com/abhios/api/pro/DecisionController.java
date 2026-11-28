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
@RequestMapping("/api/v1/workspaces/{workspaceId}/decisions")
public class DecisionController {

    private final ProService proService;

    public DecisionController(ProService proService) {
        this.proService = proService;
    }

    @GetMapping
    public List<ProDtos.DecisionResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return proService.listDecisions(principal.getId(), workspaceId);
    }

    @PostMapping
    public ProDtos.DecisionResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody ProDtos.CreateDecisionRequest request) {
        return proService.createDecision(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{decisionId}")
    public ProDtos.DecisionResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID decisionId,
            @Valid @RequestBody ProDtos.UpdateDecisionRequest request) {
        return proService.updateDecision(principal.getId(), workspaceId, decisionId, request);
    }
}
