package com.abhios.api.ai;

import com.abhios.ai.AiService;
import com.abhios.api.dto.AiDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.AiSettingsService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AiController {

    private final AiService aiService;
    private final AiSettingsService aiSettingsService;

    public AiController(AiService aiService, AiSettingsService aiSettingsService) {
        this.aiService = aiService;
        this.aiSettingsService = aiSettingsService;
    }

    @GetMapping("/ai/providers")
    public List<Map<String, Object>> providers(@AuthenticationPrincipal UserPrincipal principal) {
        return aiService.listProviders();
    }

    @GetMapping("/ai/settings")
    public AiDtos.AiSettingsResponse getSettings(@AuthenticationPrincipal UserPrincipal principal) {
        return aiSettingsService.getSettings(principal.getId());
    }

    @PutMapping("/ai/settings")
    public AiDtos.AiSettingsResponse updateSettings(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody AiDtos.UpdateAiSettingsRequest body) {
        return aiSettingsService.updateSettings(principal.getId(), body);
    }

    @GetMapping("/ai/models")
    public AiDtos.ModelsCatalogResponse models(@AuthenticationPrincipal UserPrincipal principal) {
        return aiSettingsService.catalog(principal.getId());
    }

    @PostMapping("/ai/models/refresh")
    public AiDtos.ModelsCatalogResponse refreshModels(@AuthenticationPrincipal UserPrincipal principal) {
        return aiSettingsService.refreshAndAutoSelect(principal.getId());
    }

    @GetMapping("/workspaces/{workspaceId}/ai/insights")
    public Map<String, Object> insights(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) String focus) {
        return aiService.insights(principal.getId(), workspaceId, focus);
    }

    @PostMapping("/workspaces/{workspaceId}/ai/assist")
    public AiDtos.AssistResponse assist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody AiDtos.AssistRequest body) {
        return aiService.assist(principal.getId(), workspaceId, body);
    }
}
