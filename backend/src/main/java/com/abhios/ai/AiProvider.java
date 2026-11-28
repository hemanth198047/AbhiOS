package com.abhios.ai;

import java.util.List;
import java.util.UUID;

public interface AiProvider {
    String id();

    /** Human label for Settings. */
    default String displayName() {
        return id();
    }

    boolean paid();

    /** Soft availability without user settings (e.g. runtime present). */
    boolean available();

    boolean enabled();

    List<AiInsight> insights(UUID userId, UUID workspaceId, InsightRequest request);

    /** Optional free-form assist; empty when unsupported. */
    default String assist(UUID userId, UUID workspaceId, String kind, String input, String modelId) {
        return "";
    }
}
