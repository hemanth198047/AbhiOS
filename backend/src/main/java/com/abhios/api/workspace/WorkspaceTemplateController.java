package com.abhios.api.workspace;

import com.abhios.security.UserPrincipal;
import com.abhios.service.WorkspaceTemplateService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class WorkspaceTemplateController {

    private final WorkspaceTemplateService workspaceTemplateService;

    public WorkspaceTemplateController(WorkspaceTemplateService workspaceTemplateService) {
        this.workspaceTemplateService = workspaceTemplateService;
    }

    @GetMapping("/workspace-templates")
    public List<Map<String, String>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return workspaceTemplateService.listTemplates();
    }

    @PostMapping("/workspaces/{workspaceId}/templates/{templateKey}")
    public Map<String, Object> apply(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String templateKey) {
        return workspaceTemplateService.apply(principal.getId(), workspaceId, templateKey);
    }
}
