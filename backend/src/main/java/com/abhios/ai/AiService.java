package com.abhios.ai;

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

    public AiService(List<AiProvider> providers, WorkspaceAccessService workspaceAccessService) {
        this.providers = providers;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> insights(UUID userId, UUID workspaceId, String focus) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        AiProvider provider = providers.stream()
                .filter(AiProvider::enabled)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No AI provider enabled"));
        List<AiInsight> insights = provider.insights(userId, workspaceId, new InsightRequest(focus));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("provider", provider.id());
        payload.put("paid", false);
        payload.put("insights", insights);
        return payload;
    }

    public List<Map<String, Object>> listProviders() {
        return providers.stream()
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.id());
                    m.put("enabled", p.enabled());
                    m.put("paid", false);
                    return m;
                })
                .toList();
    }
}
