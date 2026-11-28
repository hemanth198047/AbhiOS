package com.abhios.ai;

import com.abhios.domain.ai.UserAiSettings;
import com.abhios.domain.ai.UserAiSettingsRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Free local LLM via Ollama. Never paid. Disabled/unavailable when Ollama is down.
 */
@Component
public class OllamaInsightProvider implements AiProvider {

    private final OllamaClient ollamaClient;
    private final UserAiSettingsRepository settingsRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String defaultBaseUrl;
    private final DeterministicInsightProvider fallback;

    public OllamaInsightProvider(
            OllamaClient ollamaClient,
            UserAiSettingsRepository settingsRepository,
            DeterministicInsightProvider fallback,
            @Value("${abhios.ai.ollama.base-url:http://127.0.0.1:11434}") String defaultBaseUrl) {
        this.ollamaClient = ollamaClient;
        this.settingsRepository = settingsRepository;
        this.fallback = fallback;
        this.defaultBaseUrl = defaultBaseUrl;
    }

    @Override
    public String id() {
        return "ollama";
    }

    @Override
    public String displayName() {
        return "Ollama (local free models)";
    }

    @Override
    public boolean paid() {
        return false;
    }

    @Override
    public boolean available() {
        return ollamaClient.isReachable(resolveBaseUrl(null));
    }

    @Override
    public boolean enabled() {
        return available();
    }

    @Override
    public List<AiInsight> insights(UUID userId, UUID workspaceId, InsightRequest request) {
        UserAiSettings settings = settingsRepository.findById(userId).orElse(null);
        String base = resolveBaseUrl(settings);
        String model = settings != null && settings.getPreferredModel() != null
                ? settings.getPreferredModel()
                : "llama3.2:1b";
        if ("builtin".equals(model) || "deterministic-local".equals(model)) {
            return fallback.insights(userId, workspaceId, request);
        }

        List<AiInsight> baseInsights = fallback.insights(userId, workspaceId, request);
        String context = baseInsights.stream()
                .map(i -> "- " + i.title() + ": " + i.detail())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("No urgent signals.");
        String focus = request == null || request.focus() == null ? "general" : request.focus();
        String system =
                """
                You are AbhiOS local assistant. Free/local only. Be concise.
                Return ONLY a JSON array of up to 3 objects with keys:
                category, title, detail, confidence (0-1).
                Never invent private facts. Stay workspace-scoped.
                """;
        String user = "Focus=" + focus + "\nSignals:\n" + context;
        Optional<String> raw = ollamaClient.chat(base, model, system, user);
        if (raw.isEmpty()) {
            return baseInsights;
        }
        List<AiInsight> parsed = parseInsights(raw.get());
        return parsed.isEmpty() ? baseInsights : parsed;
    }

    @Override
    public String assist(UUID userId, UUID workspaceId, String kind, String input, String modelId) {
        UserAiSettings settings = settingsRepository.findById(userId).orElse(null);
        String base = resolveBaseUrl(settings);
        String model = modelId == null || modelId.isBlank()
                ? (settings != null ? settings.getPreferredModel() : "llama3.2:1b")
                : modelId;
        if (!ollamaClient.isReachable(base)) {
            return fallback.assist(userId, workspaceId, kind, input, modelId);
        }
        String system =
                """
                You are AbhiOS local free-model assistant. Short practical answers.
                Do not claim you took actions. Respect privacy.
                """;
        String user = "Kind=" + kind + "\nInput:\n" + (input == null ? "" : input);
        return ollamaClient.chat(base, model, system, user).orElseGet(() -> fallback.assist(userId, workspaceId, kind, input, modelId));
    }

    private String resolveBaseUrl(UserAiSettings settings) {
        if (settings != null && settings.getOllamaBaseUrl() != null && !settings.getOllamaBaseUrl().isBlank()) {
            return settings.getOllamaBaseUrl().trim();
        }
        return defaultBaseUrl;
    }

    private List<AiInsight> parseInsights(String raw) {
        try {
            String json = raw;
            int start = raw.indexOf('[');
            int end = raw.lastIndexOf(']');
            if (start >= 0 && end > start) {
                json = raw.substring(start, end + 1);
            }
            JsonNode arr = objectMapper.readTree(json);
            List<AiInsight> out = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    out.add(new AiInsight(
                            n.path("category").asText("general"),
                            n.path("title").asText("Insight"),
                            n.path("detail").asText(""),
                            n.path("confidence").asDouble(0.6)));
                }
            }
            return out;
        } catch (Exception e) {
            return List.of();
        }
    }
}
