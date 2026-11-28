package com.abhios.ai;

public record ResolvedAiModel(
        String providerId, String modelId, String displayName, boolean paid, boolean local, String reason) {}
