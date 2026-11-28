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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/achievements")
public class AchievementController {

    private final ProService proService;

    public AchievementController(ProService proService) {
        this.proService = proService;
    }

    @GetMapping
    public List<ProDtos.AchievementResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return proService.listAchievements(principal.getId(), workspaceId);
    }

    @PostMapping
    public ProDtos.AchievementResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody ProDtos.CreateAchievementRequest request) {
        return proService.createAchievement(principal.getId(), workspaceId, request);
    }
}
