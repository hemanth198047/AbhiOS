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
import com.abhios.integration.IntegrationProvider;
import java.time.Instant;
import java.util.ArrayList;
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

    private IntegrationProvider requireProvider(String key) {
        return providers.stream()
                .filter(p -> p.key().equals(key))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown integration: " + key));
    }
}
