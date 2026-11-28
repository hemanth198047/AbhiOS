package com.abhios.api.growth;

import com.abhios.api.dto.GrowthDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.GrowthService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/reflections")
public class ReflectionController {

    private final GrowthService growthService;

    public ReflectionController(GrowthService growthService) {
        this.growthService = growthService;
    }

    @GetMapping
    public List<GrowthDtos.ReflectionResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return growthService.listReflections(principal.getId(), workspaceId);
    }

    @PostMapping
    public GrowthDtos.ReflectionResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody GrowthDtos.CreateReflectionRequest request) {
        return growthService.createReflection(principal.getId(), workspaceId, request);
    }
}
