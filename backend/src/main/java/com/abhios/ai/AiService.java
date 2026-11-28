package com.abhios.ai;

import com.abhios.api.dto.AiDtos;
import com.abhios.domain.ai.UserAiSettings;
import com.abhios.service.AiSettingsService;
import com.abhios.service.WorkspaceAccessService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiService {

    private final List<AiProvider> providers;
    private final WorkspaceAccessService workspaceAccessService;
    private final AiSettingsService aiSettingsService;
    private final DeterministicInsightProvider deterministicInsightProvider;

    public AiService(
            List<AiProvider> providers,
            WorkspaceAccessService workspaceAccessService,
            AiSettingsService aiSettingsService,
            DeterministicInsightProvider deterministicInsightProvider) {
        this.providers = providers;
        this.workspaceAccessService = workspaceAccessService;
        this.aiSettingsService = aiSettingsService;
        this.deterministicInsightProvider = deterministicInsightProvider;
    }

    @Transactional
    public Map<String, Object> insights(UUID userId, UUID workspaceId, String focus) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        UserAiSettings settings = aiSettingsService.getOrCreate(userId);
        ResolvedAiModel active = aiSettingsService.resolveActiveModel(settings);
        AiProvider provider = findProvider(active.providerId());
        List<AiInsight> insights;
        try {
            insights = provider.insights(userId, workspaceId, new InsightRequest(focus));
        } catch (Exception e) {
            insights = deterministicInsightProvider.insights(userId, workspaceId, new InsightRequest(focus));
            active = new ResolvedAiModel(
                    "deterministic-local",
                    "builtin",
                    "Deterministic local",
                    false,
                    true,
                    "Provider failed — deterministic fallback");
            provider = deterministicInsightProvider;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("provider", provider.id());
        payload.put("model", active.modelId());
        payload.put("paid", false);
        payload.put("selectionReason", active.reason());
        payload.put("insights", insights);
        return payload;
    }

    @Transactional
    public AiDtos.AssistResponse assist(UUID userId, UUID workspaceId, AiDtos.AssistRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        UserAiSettings settings = aiSettingsService.getOrCreate(userId);
        ResolvedAiModel active = aiSettingsService.resolveActiveModel(settings);
        AiProvider provider = findProvider(active.providerId());
        String output;
        try {
            output = provider.assist(userId, workspaceId, request.kind(), request.input(), active.modelId());
            if (output == null || output.isBlank()) {
                output = deterministicInsightProvider.assist(
                        userId, workspaceId, request.kind(), request.input(), active.modelId());
                active = new ResolvedAiModel(
                        "deterministic-local",
                        "builtin",
                        "Deterministic local",
                        false,
                        true,
                        "Empty LLM response — deterministic fallback");
            }
        } catch (Exception e) {
            output = deterministicInsightProvider.assist(
                    userId, workspaceId, request.kind(), request.input(), active.modelId());
            active = new ResolvedAiModel(
                    "deterministic-local",
                    "builtin",
                    "Deterministic local",
                    false,
                    true,
                    "Provider failed — deterministic fallback");
        }
        return new AiDtos.AssistResponse(active.providerId(), active.modelId(), false, output);
    }

    public List<Map<String, Object>> listProviders() {
        return providers.stream()
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.id());
                    m.put("displayName", p.displayName());
                    m.put("enabled", p.enabled());
                    m.put("available", p.available());
                    m.put("paid", p.paid());
                    return m;
                })
                .toList();
    }

    private AiProvider findProvider(String id) {
        return providers.stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .orElse(deterministicInsightProvider);
    }
}
