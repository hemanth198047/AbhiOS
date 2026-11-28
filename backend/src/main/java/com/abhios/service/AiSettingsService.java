package com.abhios.service;

import com.abhios.ai.FreeModelCatalog;
import com.abhios.ai.FreeModelCatalog.FreeModel;
import com.abhios.ai.OllamaClient;
import com.abhios.ai.ResolvedAiModel;
import com.abhios.api.dto.AiDtos;
import com.abhios.domain.ai.AiOperatingProfile;
import com.abhios.domain.ai.UserAiSettings;
import com.abhios.domain.ai.UserAiSettingsRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiSettingsService {

    private final UserAiSettingsRepository settingsRepository;
    private final OllamaClient ollamaClient;
    private final String defaultOllamaBaseUrl;

    public AiSettingsService(
            UserAiSettingsRepository settingsRepository,
            OllamaClient ollamaClient,
            @Value("${abhios.ai.ollama.base-url:http://127.0.0.1:11434}") String defaultOllamaBaseUrl) {
        this.settingsRepository = settingsRepository;
        this.ollamaClient = ollamaClient;
        this.defaultOllamaBaseUrl = defaultOllamaBaseUrl;
    }

    @Transactional
    public UserAiSettings getOrCreate(UUID userId) {
        return settingsRepository
                .findById(userId)
                .orElseGet(() -> settingsRepository.save(
                        UserAiSettings.defaults(userId, defaultOllamaBaseUrl, Instant.now())));
    }

    @Transactional
    public AiDtos.AiSettingsResponse getSettings(UUID userId) {
        UserAiSettings s = getOrCreate(userId);
        ResolvedAiModel active = resolveActiveModel(s);
        return toResponse(s, active);
    }

    @Transactional
    public AiDtos.AiSettingsResponse updateSettings(UUID userId, AiDtos.UpdateAiSettingsRequest req) {
        UserAiSettings s = getOrCreate(userId);
        AiOperatingProfile profile;
        try {
            profile = AiOperatingProfile.valueOf(req.profile().trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown AI profile");
        }
        String base = req.ollamaBaseUrl() == null || req.ollamaBaseUrl().isBlank()
                ? defaultOllamaBaseUrl
                : req.ollamaBaseUrl().trim();
        String provider = req.preferredProvider() == null || req.preferredProvider().isBlank()
                ? "deterministic-local"
                : req.preferredProvider().trim();
        String model = req.preferredModel() == null || req.preferredModel().isBlank()
                ? "builtin"
                : req.preferredModel().trim();

        // Refuse paid providers — none are registered as free catalog entries.
        if (!isKnownFreeModel(provider, model) && !"deterministic-local".equals(provider)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only free/local models can be selected");
        }

        s.apply(profile, Boolean.TRUE.equals(req.autoSelect()), provider, model, base, Instant.now());
        settingsRepository.save(s);

        if (s.isAutoSelect()) {
            ResolvedAiModel resolved = resolveActiveModel(s);
            // Persist the auto-picked available free model so the whole app uses it.
            s.apply(
                    s.getProfile(),
                    true,
                    resolved.providerId(),
                    resolved.modelId(),
                    s.getOllamaBaseUrl(),
                    Instant.now());
            settingsRepository.save(s);
        }

        return toResponse(s, resolveActiveModel(s));
    }

    @Transactional
    public AiDtos.ModelsCatalogResponse catalog(UUID userId) {
        UserAiSettings s = getOrCreate(userId);
        String base = s.getOllamaBaseUrl();
        boolean reachable = ollamaClient.isReachable(base);
        List<String> installed = reachable ? ollamaClient.listInstalledModels(base) : List.of();
        Set<String> installedSet = normalizeTags(installed);

        List<AiDtos.FreeModelResponse> models = new ArrayList<>();
        Set<String> catalogIds = new HashSet<>();
        for (FreeModel m : FreeModelCatalog.all()) {
            catalogIds.add(m.id());
            boolean available;
            String note;
            if ("deterministic-local".equals(m.providerId())) {
                available = true;
                note = "Always available";
            } else if (!reachable) {
                available = false;
                note = "Ollama not reachable at " + base;
            } else {
                available = isInstalled(m.id(), installedSet);
                note = available ? "Installed in Ollama" : "Not installed — run: ollama pull " + m.id();
            }
            if (s.getProfile() == AiOperatingProfile.OFFLINE && m.requiresLocalRuntime() && !available) {
                note = "Offline profile — install locally to enable";
            }
            models.add(new AiDtos.FreeModelResponse(
                    m.id(),
                    m.providerId(),
                    m.displayName(),
                    m.description(),
                    m.requiresLocalRuntime(),
                    available,
                    true,
                    note));
        }

        // Surface every installed Ollama tag as a free selectable model, even if not in the curated list.
        if (reachable) {
            for (String tag : installed) {
                if (catalogIds.contains(tag) || isCoveredByCatalog(tag, catalogIds)) {
                    continue;
                }
                models.add(new AiDtos.FreeModelResponse(
                        tag,
                        "ollama",
                        tag,
                        "Installed free local Ollama model.",
                        true,
                        true,
                        true,
                        "Installed in Ollama"));
            }
        }

        ResolvedAiModel active = resolveActiveModel(s);
        return new AiDtos.ModelsCatalogResponse(
                new AiDtos.ResolvedModelResponse(
                        active.providerId(),
                        active.modelId(),
                        active.displayName(),
                        active.paid(),
                        active.local(),
                        active.reason()),
                reachable,
                models);
    }

    @Transactional
    public AiDtos.ModelsCatalogResponse refreshAndAutoSelect(UUID userId) {
        UserAiSettings s = getOrCreate(userId);
        if (s.isAutoSelect()) {
            ResolvedAiModel resolved = resolveActiveModel(s);
            s.apply(
                    s.getProfile(),
                    true,
                    resolved.providerId(),
                    resolved.modelId(),
                    s.getOllamaBaseUrl(),
                    Instant.now());
            settingsRepository.save(s);
        }
        return catalog(userId);
    }

    public ResolvedAiModel resolveActiveModel(UserAiSettings s) {
        if (s.getProfile() == AiOperatingProfile.OFFLINE) {
            return deterministic("Offline profile — deterministic local only");
        }

        String base = s.getOllamaBaseUrl();
        boolean reachable = ollamaClient.isReachable(base);
        List<String> installed = reachable ? ollamaClient.listInstalledModels(base) : List.of();
        Set<String> installedSet = normalizeTags(installed);

        if (!s.isAutoSelect()) {
            if (preferredAvailable(s, installedSet, reachable)) {
                return resolvedPreference(s, "User preference");
            }
            return deterministic("Preferred model unavailable — using deterministic fallback");
        }

        // Auto-select: keep preference if available, else best available free model by rank.
        if (preferredAvailable(s, installedSet, reachable)) {
            return resolvedPreference(s, "Preferred model available");
        }

        if (reachable) {
            List<FreeModel> ranked = FreeModelCatalog.ollamaModels().stream()
                    .sorted(Comparator.comparingInt(FreeModel::preferenceRank))
                    .toList();
            for (FreeModel m : ranked) {
                if (isInstalled(m.id(), installedSet)) {
                    return new ResolvedAiModel(
                            m.providerId(),
                            m.id(),
                            m.displayName(),
                            false,
                            true,
                            "Auto-selected first available free Ollama model");
                }
            }
            // Ollama up but no catalog model installed — still try first installed tag as free local.
            if (!installed.isEmpty()) {
                String tag = installed.getFirst();
                return new ResolvedAiModel(
                        "ollama", tag, tag, false, true, "Auto-selected installed Ollama model");
            }
        }

        return deterministic("No free LLM available — deterministic local");
    }

    private ResolvedAiModel deterministic(String reason) {
        FreeModel d = FreeModelCatalog.DETERMINISTIC;
        return new ResolvedAiModel(d.providerId(), d.id(), d.displayName(), false, true, reason);
    }

    private ResolvedAiModel resolvedPreference(UserAiSettings s, String reason) {
        return findCatalog(s.getPreferredProvider(), s.getPreferredModel())
                .map(match -> new ResolvedAiModel(
                        match.providerId(), match.id(), match.displayName(), false, true, reason))
                .orElseGet(() -> new ResolvedAiModel(
                        s.getPreferredProvider(),
                        s.getPreferredModel(),
                        s.getPreferredModel(),
                        false,
                        true,
                        reason));
    }

    private boolean preferredAvailable(UserAiSettings s, Set<String> installed, boolean ollamaUp) {
        String provider = s.getPreferredProvider();
        String model = s.getPreferredModel();
        if (provider == null || model == null) return false;
        if ("deterministic-local".equals(provider) || "builtin".equals(model)) return true;
        if ("ollama".equals(provider)) return ollamaUp && isInstalled(model, installed);
        return false;
    }

    private static boolean isKnownFreeModel(String provider, String model) {
        if ("deterministic-local".equals(provider) || "builtin".equals(model)) return true;
        if ("ollama".equals(provider) && model != null && !model.isBlank()) {
            // Any Ollama tag is treated as free/local — refuse only unknown paid providers.
            return true;
        }
        return FreeModelCatalog.all().stream()
                .anyMatch(m -> m.providerId().equals(provider) && m.id().equals(model));
    }

    private static java.util.Optional<FreeModel> findCatalog(String provider, String model) {
        return FreeModelCatalog.all().stream()
                .filter(m -> m.providerId().equals(provider) && m.id().equals(model))
                .findFirst();
    }

    private static Set<String> normalizeTags(List<String> installed) {
        Set<String> set = new HashSet<>();
        for (String t : installed) {
            set.add(t);
            // Ollama may report "llama3.2:1b" or "llama3.2:1b-..." — also match base before digest
            int slash = t.indexOf('/');
            String bare = slash >= 0 ? t.substring(slash + 1) : t;
            set.add(bare);
        }
        return set;
    }

    private static boolean isInstalled(String catalogId, Set<String> installed) {
        if (installed.contains(catalogId)) return true;
        boolean catalogHasTag = catalogId.contains(":");
        for (String tag : installed) {
            if (tag.equals(catalogId)
                    || tag.startsWith(catalogId + "-")
                    || tag.startsWith(catalogId + "@")) {
                return true;
            }
            // Catalog "tinyllama" matches installed "tinyllama:latest"
            if (!catalogHasTag) {
                String tagBase = tag.contains(":") ? tag.substring(0, tag.indexOf(':')) : tag;
                if (catalogId.equalsIgnoreCase(tagBase) || tag.startsWith(catalogId + ":")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isCoveredByCatalog(String installedTag, Set<String> catalogIds) {
        for (String id : catalogIds) {
            if (isInstalled(id, Set.of(installedTag))) {
                return true;
            }
        }
        return false;
    }

    private static AiDtos.AiSettingsResponse toResponse(UserAiSettings s, ResolvedAiModel active) {
        return new AiDtos.AiSettingsResponse(
                s.getProfile().name(),
                s.isAutoSelect(),
                s.getPreferredProvider(),
                s.getPreferredModel(),
                s.getOllamaBaseUrl(),
                new AiDtos.ResolvedModelResponse(
                        active.providerId(),
                        active.modelId(),
                        active.displayName(),
                        active.paid(),
                        active.local(),
                        active.reason()),
                s.getUpdatedAt());
    }
}
