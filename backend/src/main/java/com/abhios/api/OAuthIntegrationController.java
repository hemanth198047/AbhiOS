package com.abhios.api;

import com.abhios.api.dto.IntegrationDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.OAuthCalendarService;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class OAuthIntegrationController {

    private final OAuthCalendarService oauthCalendarService;

    public OAuthIntegrationController(OAuthCalendarService oauthCalendarService) {
        this.oauthCalendarService = oauthCalendarService;
    }

    @GetMapping("/workspaces/{workspaceId}/integrations/{providerKey}/oauth/start")
    public IntegrationDtos.OAuthStartResponse start(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String providerKey) {
        return oauthCalendarService.start(principal.getId(), workspaceId, providerKey);
    }

    /** Browser redirect target — public callback; state carries workspace+user. */
    @GetMapping("/integrations/oauth/{providerKey}/callback")
    public ResponseEntity<Void> callback(
            @PathVariable String providerKey, @RequestParam String code, @RequestParam String state)
            throws Exception {
        String redirect = oauthCalendarService.handleCallback(providerKey, code, state);
        return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, redirect).build();
    }

    @PostMapping("/workspaces/{workspaceId}/integrations/{providerKey}/oauth/sync")
    public IntegrationDtos.SyncResult sync(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable String providerKey)
            throws Exception {
        return oauthCalendarService.sync(principal.getId(), workspaceId, providerKey);
    }
}
