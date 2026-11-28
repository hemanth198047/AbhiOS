package com.abhios.api.ai;

import com.abhios.ai.AiService;
import com.abhios.security.UserPrincipal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/ai/providers")
    public List<Map<String, Object>> providers(@AuthenticationPrincipal UserPrincipal principal) {
        return aiService.listProviders();
    }

    @GetMapping("/workspaces/{workspaceId}/ai/insights")
    public Map<String, Object> insights(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) String focus) {
        return aiService.insights(principal.getId(), workspaceId, focus);
    }
}
