package com.abhios.service;

import com.abhios.api.dto.IntegrationDtos;
import com.abhios.domain.integration.IntegrationConnection;
import com.abhios.domain.integration.IntegrationConnectionRepository;
import com.abhios.exception.ApiException;
import com.abhios.integration.GoogleCalendarIntegration;
import com.abhios.integration.OutlookCalendarIntegration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OAuthCalendarService {

    private final GoogleCalendarIntegration google;
    private final OutlookCalendarIntegration outlook;
    private final IntegrationConnectionRepository connectionRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String googleRedirect;
    private final String outlookRedirect;
    private final String publicAppBase;

    public OAuthCalendarService(
            GoogleCalendarIntegration google,
            OutlookCalendarIntegration outlook,
            IntegrationConnectionRepository connectionRepository,
            WorkspaceAccessService workspaceAccessService,
            @Value("${abhios.integrations.google.redirect-uri:http://127.0.0.1:8080/api/v1/integrations/oauth/google/callback}")
                    String googleRedirect,
            @Value("${abhios.integrations.outlook.redirect-uri:http://127.0.0.1:8080/api/v1/integrations/oauth/outlook/callback}")
                    String outlookRedirect,
            @Value("${abhios.public-app-base:http://127.0.0.1:5173}") String publicAppBase) {
        this.google = google;
        this.outlook = outlook;
        this.connectionRepository = connectionRepository;
        this.workspaceAccessService = workspaceAccessService;
        this.googleRedirect = googleRedirect;
        this.outlookRedirect = outlookRedirect;
        this.publicAppBase = publicAppBase;
    }

    @Transactional(readOnly = true)
    public IntegrationDtos.OAuthStartResponse start(UUID userId, UUID workspaceId, String providerKey) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        String state = workspaceId + ":" + userId;
        if (GoogleCalendarIntegration.KEY.equals(providerKey)) {
            if (!google.credentialsConfigured()) {
                return new IntegrationDtos.OAuthStartResponse(providerKey, null, false);
            }
            String url = UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                    .queryParam("client_id", google.clientId())
                    .queryParam("redirect_uri", googleRedirect)
                    .queryParam("response_type", "code")
                    .queryParam("scope", "https://www.googleapis.com/auth/calendar.readonly")
                    .queryParam("access_type", "offline")
                    .queryParam("prompt", "consent")
                    .queryParam("state", state)
                    .build(true)
                    .toUriString();
            return new IntegrationDtos.OAuthStartResponse(providerKey, url, true);
        }
        if (OutlookCalendarIntegration.KEY.equals(providerKey)) {
            if (!outlook.credentialsConfigured()) {
                return new IntegrationDtos.OAuthStartResponse(providerKey, null, false);
            }
            String url = UriComponentsBuilder.fromUriString(
                            "https://login.microsoftonline.com/" + outlook.tenant() + "/oauth2/v2.0/authorize")
                    .queryParam("client_id", outlook.clientId())
                    .queryParam("redirect_uri", outlookRedirect)
                    .queryParam("response_type", "code")
                    .queryParam("scope", "offline_access Calendars.Read")
                    .queryParam("state", state)
                    .build(true)
                    .toUriString();
            return new IntegrationDtos.OAuthStartResponse(providerKey, url, true);
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported OAuth provider");
    }

    @Transactional
    public String handleCallback(String providerKey, String code, String state) throws Exception {
        String[] parts = state == null ? new String[0] : state.split(":", 2);
        if (parts.length != 2) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OAuth state");
        }
        UUID workspaceId = UUID.fromString(parts[0]);
        UUID userId = UUID.fromString(parts[1]);
        workspaceAccessService.requireMembership(workspaceId, userId);

        Map<String, Object> tokenPayload;
        if (GoogleCalendarIntegration.KEY.equals(providerKey)) {
            tokenPayload = exchangeGoogle(code);
        } else if (OutlookCalendarIntegration.KEY.equals(providerKey)) {
            tokenPayload = exchangeOutlook(code);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported OAuth provider");
        }

        Instant now = Instant.now();
        String config = objectMapper.writeValueAsString(tokenPayload);
        IntegrationConnection connection = connectionRepository
                .findByWorkspaceIdAndProviderKey(workspaceId, providerKey)
                .orElseGet(() -> connectionRepository.save(new IntegrationConnection(
                        UUID.randomUUID(),
                        workspaceId,
                        providerKey,
                        true,
                        providerKey,
                        config,
                        now)));
        connection.setEnabled(true, now);
        connection.setConfigJson(config, now);
        connectionRepository.save(connection);

        return publicAppBase + "/settings?oauth=" + URLEncoder.encode(providerKey, StandardCharsets.UTF_8)
                + "&status=connected";
    }

    private Map<String, Object> exchangeGoogle(String code) throws Exception {
        if (!google.credentialsConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Google OAuth is not configured");
        }
        String body = "code=" + enc(code)
                + "&client_id=" + enc(google.clientId())
                + "&client_secret=" + enc(google.clientSecret())
                + "&redirect_uri=" + enc(googleRedirect)
                + "&grant_type=authorization_code";
        JsonNode json = postForm("https://oauth2.googleapis.com/token", body);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("provider", GoogleCalendarIntegration.KEY);
        out.put("access_token", text(json, "access_token"));
        out.put("refresh_token", text(json, "refresh_token"));
        out.put("token_type", text(json, "token_type"));
        out.put("expires_in", json.path("expires_in").asLong(0));
        out.put("obtained_at", Instant.now().toString());
        return out;
    }

    private Map<String, Object> exchangeOutlook(String code) throws Exception {
        if (!outlook.credentialsConfigured()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Outlook OAuth is not configured");
        }
        String body = "code=" + enc(code)
                + "&client_id=" + enc(outlook.clientId())
                + "&client_secret=" + enc(outlook.clientSecret())
                + "&redirect_uri=" + enc(outlookRedirect)
                + "&grant_type=authorization_code";
        JsonNode json = postForm(
                "https://login.microsoftonline.com/" + outlook.tenant() + "/oauth2/v2.0/token", body);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("provider", OutlookCalendarIntegration.KEY);
        out.put("access_token", text(json, "access_token"));
        out.put("refresh_token", text(json, "refresh_token"));
        out.put("token_type", text(json, "token_type"));
        out.put("expires_in", json.path("expires_in").asLong(0));
        out.put("obtained_at", Instant.now().toString());
        return out;
    }

    private JsonNode postForm(String url, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> res =
                HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "OAuth token exchange failed (" + res.statusCode() + ")");
        }
        return objectMapper.readTree(res.body());
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String text(JsonNode node, String field) {
        String v = node.path(field).asText(null);
        return v == null || v.isBlank() ? null : v;
    }
}
