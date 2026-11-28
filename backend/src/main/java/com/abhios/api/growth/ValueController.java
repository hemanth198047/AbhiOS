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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/values")
public class ValueController {

    private final GrowthService growthService;

    public ValueController(GrowthService growthService) {
        this.growthService = growthService;
    }

    @GetMapping
    public List<GrowthDtos.ValueResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return growthService.listValues(principal.getId(), workspaceId);
    }

    @PostMapping
    public GrowthDtos.ValueResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody GrowthDtos.CreateValueRequest request) {
        return growthService.createValue(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{valueId}")
    public GrowthDtos.ValueResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID valueId,
            @Valid @RequestBody GrowthDtos.UpdateValueRequest request) {
        return growthService.updateValue(principal.getId(), workspaceId, valueId, request);
    }
}
