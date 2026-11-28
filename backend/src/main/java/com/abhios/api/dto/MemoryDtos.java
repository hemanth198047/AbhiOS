package com.abhios.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class MemoryDtos {
    private MemoryDtos() {}

    public record MemoryResponse(
            UUID id,
            UUID workspaceId,
            String kind,
            String content,
            String sensitivity,
            String sourceRef,
            boolean excludeFromAi,
            Instant expiresAt,
            Instant createdAt,
            Instant updatedAt) {}

    public record CreateMemoryRequest(
            @NotBlank @Size(max = 64) String kind,
            @NotBlank @Size(max = 4000) String content,
            @Size(max = 32) String sensitivity,
            @Size(max = 300) String sourceRef,
            Boolean excludeFromAi,
            Instant expiresAt) {}

    public record UpdateMemoryRequest(
            @NotBlank @Size(max = 64) String kind,
            @NotBlank @Size(max = 4000) String content,
            @Size(max = 32) String sensitivity,
            @Size(max = 300) String sourceRef,
            @NotNull Boolean excludeFromAi,
            Instant expiresAt) {}
}
