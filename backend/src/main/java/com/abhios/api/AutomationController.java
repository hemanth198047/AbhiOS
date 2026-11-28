package com.abhios.api;

import com.abhios.security.UserPrincipal;
import com.abhios.service.AutomationService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/automation")
public class AutomationController {

    private final AutomationService automationService;

    public AutomationController(AutomationService automationService) {
        this.automationService = automationService;
    }

    @GetMapping("/insights")
    public Map<String, Object> insights(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) List<UUID> workspaceIds) {
        return automationService.insights(principal.getId(), workspaceIds);
    }
}
