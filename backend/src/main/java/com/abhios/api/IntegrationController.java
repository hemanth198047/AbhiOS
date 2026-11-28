package com.abhios.api;

import com.abhios.api.dto.IntegrationDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.IntegrationService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/integrations")
public class IntegrationController {

    private final IntegrationService integrationService;

    public IntegrationController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @GetMapping
    public List<IntegrationDtos.ProviderInfo> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return integrationService.list(principal.getId(), workspaceId);
    }

    @PutMapping("/{providerKey}/enabled")
    public IntegrationDtos.ProviderInfo setEnabled(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String providerKey,
            @Valid @RequestBody IntegrationDtos.SetEnabledRequest request) {
        return integrationService.setEnabled(principal.getId(), workspaceId, providerKey, request.enabled());
    }

    @GetMapping(value = "/ics/export", produces = "text/calendar")
    public ResponseEntity<byte[]> exportIcs(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        String ics = integrationService.exportIcs(principal.getId(), workspaceId);
        byte[] body = ics.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"abhios-calendar.ics\"")
                .contentType(MediaType.parseMediaType("text/calendar"))
                .body(body);
    }

    @PostMapping("/ics/import")
    public IntegrationDtos.ImportResult importIcsJson(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody IntegrationDtos.ImportIcsRequest request) {
        return integrationService.importIcs(principal.getId(), workspaceId, request.ics());
    }

    @PostMapping(value = "/ics/import-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public IntegrationDtos.ImportResult importIcsFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @RequestParam("file") MultipartFile file)
            throws Exception {
        String ics = new String(file.getBytes(), StandardCharsets.UTF_8);
        return integrationService.importIcs(principal.getId(), workspaceId, ics);
    }

    @PutMapping("/ics-feed/url")
    public IntegrationDtos.ProviderInfo setFeedUrl(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody IntegrationDtos.SetFeedUrlRequest request) {
        return integrationService.setFeedUrl(principal.getId(), workspaceId, request.feedUrl());
    }

    @PostMapping("/ics-feed/sync")
    public IntegrationDtos.SyncResult syncFeed(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) throws Exception {
        return integrationService.syncFeed(principal.getId(), workspaceId);
    }
}
