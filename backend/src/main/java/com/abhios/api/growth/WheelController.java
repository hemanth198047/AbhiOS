package com.abhios.api.growth;

import com.abhios.api.dto.GrowthDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.GrowthService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/wheel")
public class WheelController {

    private final GrowthService growthService;

    public WheelController(GrowthService growthService) {
        this.growthService = growthService;
    }

    @GetMapping("/domains")
    public Map<String, List<String>> domains(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return Map.of("domains", growthService.wheelDomains(principal.getId(), workspaceId));
    }

    @GetMapping
    public List<GrowthDtos.WheelAssessmentResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return growthService.listWheels(principal.getId(), workspaceId);
    }

    @GetMapping("/{assessmentId}")
    public GrowthDtos.WheelAssessmentResponse get(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID assessmentId) {
        return growthService.getWheel(principal.getId(), workspaceId, assessmentId);
    }

    @PostMapping
    public GrowthDtos.WheelAssessmentResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody GrowthDtos.CreateWheelRequest request) {
        return growthService.createWheel(principal.getId(), workspaceId, request);
    }
}
