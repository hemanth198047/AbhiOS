package com.abhios.ai;

import java.util.List;

/**
 * Curated free / OSS models. Paid cloud models are intentionally absent.
 * Availability is probed at runtime (Ollama tags, etc.).
 */
public final class FreeModelCatalog {

    public record FreeModel(
            String id,
            String providerId,
            String displayName,
            String description,
            boolean requiresLocalRuntime,
            int preferenceRank) {}

    private FreeModelCatalog() {}

    public static final FreeModel DETERMINISTIC = new FreeModel(
            "builtin",
            "deterministic-local",
            "Deterministic local",
            "Rule-based insights. Always free, always available, no network.",
            false,
            100);

    /** Smaller / common Ollama tags preferred first when auto-selecting. */
    public static List<FreeModel> ollamaModels() {
        return List.of(
                new FreeModel(
                        "llama3.2:1b",
                        "ollama",
                        "Llama 3.2 1B",
                        "Tiny free local model — good default on modest GPUs.",
                        true,
                        10),
                new FreeModel(
                        "llama3.2:3b",
                        "ollama",
                        "Llama 3.2 3B",
                        "Small free local model — solid everyday assistant.",
                        true,
                        20),
                new FreeModel(
                        "phi3:mini",
                        "ollama",
                        "Phi-3 Mini",
                        "Microsoft Phi-3 mini via Ollama (free, local).",
                        true,
                        30),
                new FreeModel(
                        "gemma2:2b",
                        "ollama",
                        "Gemma 2 2B",
                        "Google Gemma 2 2B via Ollama (free, local).",
                        true,
                        40),
                new FreeModel(
                        "qwen2.5:3b",
                        "ollama",
                        "Qwen 2.5 3B",
                        "Alibaba Qwen 2.5 3B via Ollama (free, local).",
                        true,
                        50),
                new FreeModel(
                        "mistral:7b",
                        "ollama",
                        "Mistral 7B",
                        "Mistral 7B via Ollama — needs more VRAM.",
                        true,
                        60),
                new FreeModel(
                        "tinyllama",
                        "ollama",
                        "TinyLlama",
                        "Very small free local model for low-spec machines.",
                        true,
                        15));
    }

    public static List<FreeModel> all() {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of(DETERMINISTIC), ollamaModels().stream())
                .toList();
    }
}
