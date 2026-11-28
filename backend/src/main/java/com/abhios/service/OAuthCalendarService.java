package com.abhios.service;

import com.abhios.api.dto.IntegrationDtos;
import com.abhios.commercial.FeatureGate.Feature;
import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventRepository;
import com.abhios.domain.calendar.CalendarEventType;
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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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
    private final CalendarEventRepository calendarEventRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final EntitlementService entitlementService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String googleRedirect;
    private final String outlookRedirect;
    private final String publicAppBase;

    public OAuthCalendarService(
            GoogleCalendarIntegration google,
            OutlookCalendarIntegration outlook,
            IntegrationConnectionRepository connectionRepository,
            CalendarEventRepository calendarEventRepository,
            WorkspaceAccessService workspaceAccessService,
            EntitlementService entitlementService,
            @Value("${abhios.integrations.google.redirect-uri:http://127.0.0.1:8080/api/v1/integrations/oauth/google/callback}")
                    String googleRedirect,
            @Value("${abhios.integrations.outlook.redirect-uri:http://127.0.0.1:8080/api/v1/integrations/oauth/outlook/callback}")
                    String outlookRedirect,
            @Value("${abhios.public-app-base:http://127.0.0.1:5173}") String publicAppBase) {
        this.google = google;
        this.outlook = outlook;
        this.connectionRepository = connectionRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.workspaceAccessService = workspaceAccessService;
        this.entitlementService = entitlementService;
        this.googleRedirect = googleRedirect;
        this.outlookRedirect = outlookRedirect;
        this.publicAppBase = publicAppBase;
    }

    @Transactional(readOnly = true)
    public IntegrationDtos.OAuthStartResponse start(UUID userId, UUID workspaceId, String providerKey) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        entitlementService.requireFeature(userId, Feature.OAUTH_CALENDAR);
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

    @Transactional
    public IntegrationDtos.SyncResult sync(UUID userId, UUID workspaceId, String providerKey) throws Exception {
        workspaceAccessService.requireMembership(workspaceId, userId);
        entitlementService.requireFeature(userId, Feature.OAUTH_CALENDAR);
        IntegrationConnection connection = connectionRepository
                .findByWorkspaceIdAndProviderKey(workspaceId, providerKey)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Provider not connected"));
        if (connection.getConfigJson() == null || connection.getConfigJson().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OAuth tokens missing — Connect again");
        }
        JsonNode config = objectMapper.readTree(connection.getConfigJson());
        String accessToken = text(config, "access_token");
        if (accessToken == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Access token missing — Connect again");
        }
        int imported;
        if (GoogleCalendarIntegration.KEY.equals(providerKey)) {
            imported = syncGoogleEvents(workspaceId, accessToken);
        } else if (OutlookCalendarIntegration.KEY.equals(providerKey)) {
            imported = syncOutlookEvents(workspaceId, accessToken);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported OAuth provider");
        }
        connection.setEnabled(true, Instant.now());
        connectionRepository.save(connection);
        return new IntegrationDtos.SyncResult(imported, "Synced " + imported + " event(s) from " + providerKey);
    }

    private int syncGoogleEvents(UUID workspaceId, String accessToken) throws Exception {
        String url =
                "https://www.googleapis.com/calendar/v3/calendars/primary/events?maxResults=50&singleEvents=true&orderBy=startTime&timeMin="
                        + URLEncoder.encode(Instant.now().minus(Duration.ofDays(1)).toString(), StandardCharsets.UTF_8);
        JsonNode root = getJson(url, accessToken);
        int imported = 0;
        Instant now = Instant.now();
        for (JsonNode item : root.path("items")) {
            String title = item.path("summary").asText("Untitled");
            Instant start = parseGoogleTime(item.path("start"));
            Instant end = parseGoogleTime(item.path("end"));
            if (start == null || end == null || !end.isAfter(start)) {
                continue;
            }
            calendarEventRepository.save(new CalendarEvent(
                    UUID.randomUUID(),
                    workspaceId,
                    title.length() > 300 ? title.substring(0, 300) : title,
                    item.path("description").asText(null),
                    start,
                    end,
                    item.path("start").has("date"),
                    CalendarEventType.EVENT,
                    null,
                    now));
            imported++;
        }
        return imported;
    }

    private int syncOutlookEvents(UUID workspaceId, String accessToken) throws Exception {
        String url =
                "https://graph.microsoft.com/v1.0/me/events?$top=50&$orderby=start/dateTime&$select=subject,bodyPreview,start,end,isAllDay";
        JsonNode root = getJson(url, accessToken);
        int imported = 0;
        Instant now = Instant.now();
        for (JsonNode item : root.path("value")) {
            String title = item.path("subject").asText("Untitled");
            Instant start = parseOutlookTime(item.path("start").path("dateTime").asText(null));
            Instant end = parseOutlookTime(item.path("end").path("dateTime").asText(null));
            if (start == null || end == null || !end.isAfter(start)) {
                continue;
            }
            calendarEventRepository.save(new CalendarEvent(
                    UUID.randomUUID(),
                    workspaceId,
                    title.length() > 300 ? title.substring(0, 300) : title,
                    item.path("bodyPreview").asText(null),
                    start,
                    end,
                    item.path("isAllDay").asBoolean(false),
                    CalendarEventType.EVENT,
                    null,
                    now));
            imported++;
        }
        return imported;
    }

    private JsonNode getJson(String url, String accessToken) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();
        HttpResponse<String> res =
                HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Calendar sync failed (" + res.statusCode() + ")");
        }
        return objectMapper.readTree(res.body());
    }

    private static Instant parseGoogleTime(JsonNode node) {
        if (node == null || node.isMissingNode()) return null;
        if (node.hasNonNull("dateTime")) {
            return parseFlexibleInstant(node.get("dateTime").asText());
        }
        if (node.hasNonNull("date")) {
            return LocalDate.parse(node.get("date").asText()).atStartOfDay().toInstant(ZoneOffset.UTC);
        }
        return null;
    }

    private static Instant parseOutlookTime(String value) {
        return parseFlexibleInstant(value);
    }

    private static Instant parseFlexibleInstant(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();
        try {
            if (v.endsWith("Z") || v.contains("+") || v.matches(".*[+-]\\d{2}:\\d{2}$")) {
                return OffsetDateTime.parse(v).toInstant();
            }
            // Graph often returns local-looking timestamps without offset
            if (v.length() == 19) {
                return OffsetDateTime.parse(v + "Z").toInstant();
            }
            return Instant.parse(v);
        } catch (Exception ex) {
            return null;
        }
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
