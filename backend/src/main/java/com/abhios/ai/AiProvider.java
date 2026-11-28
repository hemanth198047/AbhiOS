package com.abhios.ai;

import java.util.List;
import java.util.UUID;

public interface AiProvider {
    String id();

    boolean enabled();

    List<AiInsight> insights(UUID userId, UUID workspaceId, InsightRequest request);
}
