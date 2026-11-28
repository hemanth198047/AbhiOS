package com.abhios.domain.ai;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_ai_settings")
public class UserAiSettings {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AiOperatingProfile profile;

    @Column(name = "auto_select", nullable = false)
    private boolean autoSelect;

    @Column(name = "preferred_provider", length = 64)
    private String preferredProvider;

    @Column(name = "preferred_model", length = 128)
    private String preferredModel;

    @Column(name = "ollama_base_url", nullable = false, length = 512)
    private String ollamaBaseUrl;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserAiSettings() {}

    public UserAiSettings(
            UUID userId,
            AiOperatingProfile profile,
            boolean autoSelect,
            String preferredProvider,
            String preferredModel,
            String ollamaBaseUrl,
            Instant updatedAt) {
        this.userId = userId;
        this.profile = profile;
        this.autoSelect = autoSelect;
        this.preferredProvider = preferredProvider;
        this.preferredModel = preferredModel;
        this.ollamaBaseUrl = ollamaBaseUrl;
        this.updatedAt = updatedAt;
    }

    public static UserAiSettings defaults(UUID userId, String ollamaBaseUrl, Instant now) {
        return new UserAiSettings(
                userId, AiOperatingProfile.ZERO_COST, true, "deterministic-local", "builtin", ollamaBaseUrl, now);
    }

    public UUID getUserId() {
        return userId;
    }

    public AiOperatingProfile getProfile() {
        return profile;
    }

    public boolean isAutoSelect() {
        return autoSelect;
    }

    public String getPreferredProvider() {
        return preferredProvider;
    }

    public String getPreferredModel() {
        return preferredModel;
    }

    public String getOllamaBaseUrl() {
        return ollamaBaseUrl;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void apply(
            AiOperatingProfile profile,
            boolean autoSelect,
            String preferredProvider,
            String preferredModel,
            String ollamaBaseUrl,
            Instant now) {
        this.profile = profile;
        this.autoSelect = autoSelect;
        this.preferredProvider = preferredProvider;
        this.preferredModel = preferredModel;
        this.ollamaBaseUrl = ollamaBaseUrl;
        this.updatedAt = now;
    }
}
