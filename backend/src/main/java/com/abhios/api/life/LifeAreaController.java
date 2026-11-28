package com.abhios.api.life;

import com.abhios.api.dto.LifeDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.LifeAreaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/life/{area}")
public class LifeAreaController {

    private final LifeAreaService lifeAreaService;

    public LifeAreaController(LifeAreaService lifeAreaService) {
        this.lifeAreaService = lifeAreaService;
    }

    @GetMapping
    public List<LifeDtos.LifeAreaItemResponse> list(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String area) {
        return lifeAreaService.list(principal.getId(), workspaceId, area);
    }

    @GetMapping("/summary")
    public LifeDtos.LifeAreaSummary summary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String area) {
        return lifeAreaService.summary(principal.getId(), workspaceId, area);
    }

    @PostMapping
    public LifeDtos.LifeAreaItemResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String area,
            @Valid @RequestBody LifeDtos.CreateLifeAreaItemRequest body) {
        return lifeAreaService.create(principal.getId(), workspaceId, area, body);
    }

    @PutMapping("/{itemId}")
    public LifeDtos.LifeAreaItemResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String area,
            @PathVariable UUID itemId,
            @Valid @RequestBody LifeDtos.UpdateLifeAreaItemRequest body) {
        return lifeAreaService.update(principal.getId(), workspaceId, itemId, body);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String area,
            @PathVariable UUID itemId) {
        lifeAreaService.delete(principal.getId(), workspaceId, itemId);
    }
}
