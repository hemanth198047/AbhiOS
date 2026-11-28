package com.abhios.api.export;

import com.abhios.security.UserPrincipal;
import com.abhios.service.ExportService;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping
    public Map<String, Object> export(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return exportService.exportWorkspace(principal.getId(), workspaceId);
    }
}
