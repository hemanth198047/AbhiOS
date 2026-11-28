package com.abhios.service;

import com.abhios.api.dto.IntegrationDtos;
import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventRepository;
import com.abhios.domain.integration.IntegrationConnection;
import com.abhios.domain.integration.IntegrationConnectionRepository;
import com.abhios.domain.workspace.Workspace;
import com.abhios.exception.ApiException;
import com.abhios.integration.IcsCalendarIntegration;
import com.abhios.integration.IcsCodec;
import com.abhios.integration.IcsFeedIntegration;
import com.abhios.integration.IntegrationProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IntegrationService {

    private final List<IntegrationProvider> providers;
    private final IntegrationConnectionRepository connectionRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IntegrationService(
            List<IntegrationProvider> providers,
            IntegrationConnectionRepository connectionRepository,
            CalendarEventRepository calendarEventRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.providers = providers;
        this.connectionRepository = connectionRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional(readOnly = true)
    public List<IntegrationDtos.ProviderInfo> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Map<String, IntegrationConnection> byKey = connectionRepository
                .findByWorkspaceIdOrderByProviderKeyAsc(workspaceId)
                .stream()
                .collect(Collectors.toMap(IntegrationConnection::getProviderKey, Function.identity(), (a, b) -> a));

        return providers.stream()
                .sorted(java.util.Comparator.comparing(IntegrationProvider::key))
                .map(p -> {
                    IntegrationConnection c = byKey.get(p.key());
                    boolean enabled = c != null && c.isEnabled();
                    return new IntegrationDtos.ProviderInfo(
                            p.key(),
                            p.displayName(),
                            p.description(),
                            p.optional(),
                            p.localOnly(),
                            enabled,
                            c == null ? null : c.getId());
                })
                .toList();
    }

    @Transactional
    public IntegrationDtos.ProviderInfo setEnabled(
            UUID userId, UUID workspaceId, String providerKey, boolean enabled) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        IntegrationProvider provider = requireProvider(providerKey);
        Instant now = Instant.now();
        IntegrationConnection connection = connectionRepository
                .findByWorkspaceIdAndProviderKey(workspaceId, providerKey)
                .orElseGet(() -> {
                    IntegrationConnection created = new IntegrationConnection(
                            UUID.randomUUID(),
                            workspaceId,
                            provider.key(),
                            enabled,
                            provider.displayName(),
                            null,
                            now);
                    return connectionRepository.save(created);
                });
        connection.setEnabled(enabled, now);
        return new IntegrationDtos.ProviderInfo(
                provider.key(),
                provider.displayName(),
                provider.description(),
                provider.optional(),
                provider.localOnly(),
                connection.isEnabled(),
                connection.getId());
    }

    /**
     * Core calendar export/import works even when the ICS integration is disabled —
     * disable only hides the Settings affordance; file interchange remains available.
     * When enabled=false we still allow export/import so core never breaks.
     */
    @Transactional(readOnly = true)
    public String exportIcs(UUID userId, UUID workspaceId) {
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        List<CalendarEvent> events = calendarEventRepository.findByWorkspaceIdOrderByStartsAtAsc(workspaceId);
        return IcsCodec.exportCalendar(workspace.getName(), events);
    }

    @Transactional
    public IntegrationDtos.ImportResult importIcs(UUID userId, UUID workspaceId, String ics) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        List<IcsCodec.ParsedEvent> parsed = IcsCodec.parse(ics);
        if (parsed.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No VEVENT entries found in ICS");
        }
        Instant now = Instant.now();
        int imported = 0;
        int skipped = 0;
        List<String> warnings = new ArrayList<>();
        for (IcsCodec.ParsedEvent pe : parsed) {
            String title = pe.title() == null ? "" : pe.title().trim();
            if (title.isEmpty()) {
                skipped++;
                warnings.add("Skipped event with empty SUMMARY");
                continue;
            }
            if (title.length() > 300) {
                title = title.substring(0, 300);
                warnings.add("Truncated long title for " + pe.uid());
            }
            String notes = pe.notes();
            if (notes != null && notes.length() > 2000) {
                notes = notes.substring(0, 2000);
            }
            CalendarEvent event = new CalendarEvent(
                    UUID.randomUUID(),
                    workspaceId,
                    title,
                    notes,
                    pe.startsAt(),
                    pe.endsAt(),
                    false,
                    pe.type(),
                    null,
                    now);
            calendarEventRepository.save(event);
            imported++;
        }
        // Ensure connection row exists and mark enabled after successful use
        setEnabled(userId, workspaceId, IcsCalendarIntegration.KEY, true);
        return new IntegrationDtos.ImportResult(imported, skipped, warnings);
    }

    @Transactional
    public IntegrationDtos.ProviderInfo setFeedUrl(UUID userId, UUID workspaceId, String feedUrl) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireProvider(IcsFeedIntegration.KEY);
        String url = normalizeFeedUrl(feedUrl);
        Instant now = Instant.now();
        Map<String, Object> config = new HashMap<>();
        config.put("feedUrl", url);
        String json;
        try {
            json = objectMapper.writeValueAsString(config);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store feed URL");
        }
        IntegrationConnection connection = connectionRepository
                .findByWorkspaceIdAndProviderKey(workspaceId, IcsFeedIntegration.KEY)
                .orElseGet(() -> connectionRepository.save(new IntegrationConnection(
                        UUID.randomUUID(),
                        workspaceId,
                        IcsFeedIntegration.KEY,
                        true,
                        "Remote ICS / webcal feed",
                        json,
                        now)));
        connection.setEnabled(true, now);
        connection.setConfigJson(json, now);
        connectionRepository.save(connection);
        return setEnabled(userId, workspaceId, IcsFeedIntegration.KEY, true);
    }

    @Transactional
    public IntegrationDtos.SyncResult syncFeed(UUID userId, UUID workspaceId) throws Exception {
        workspaceAccessService.requireMembership(workspaceId, userId);
        IntegrationConnection connection = connectionRepository
                .findByWorkspaceIdAndProviderKey(workspaceId, IcsFeedIntegration.KEY)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "ICS feed not configured"));
        if (connection.getConfigJson() == null || connection.getConfigJson().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ICS feed URL missing");
        }
        String feedUrl = objectMapper.readTree(connection.getConfigJson()).path("feedUrl").asText(null);
        if (feedUrl == null || feedUrl.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ICS feed URL missing");
        }
        HttpRequest req = HttpRequest.newBuilder(URI.create(feedUrl))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> res =
                HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Feed fetch failed (" + res.statusCode() + ")");
        }
        IntegrationDtos.ImportResult imported = importIcs(userId, workspaceId, res.body());
        setEnabled(userId, workspaceId, IcsFeedIntegration.KEY, true);
        return new IntegrationDtos.SyncResult(
                imported.imported(), "Synced " + imported.imported() + " event(s) from feed");
    }

    private static String normalizeFeedUrl(String feedUrl) {
        String u = feedUrl.trim();
        if (u.startsWith("webcal://")) {
            u = "https://" + u.substring("webcal://".length());
        }
        if (!(u.startsWith("http://") || u.startsWith("https://"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Feed URL must be http(s) or webcal");
        }
        return u;
    }

    private IntegrationProvider requireProvider(String key) {
        return providers.stream()
                .filter(p -> p.key().equals(key))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown integration: " + key));
    }
}

