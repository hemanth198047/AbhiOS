package com.abhios.service;

import com.abhios.api.dto.MemoryDtos;
import com.abhios.commercial.FeatureGate;
import com.abhios.domain.ai.AiMemoryEntry;
import com.abhios.domain.ai.AiMemoryEntryRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiMemoryService {

    private final AiMemoryEntryRepository repository;
    private final WorkspaceAccessService workspaceAccessService;
    private final EntitlementService entitlementService;

    public AiMemoryService(
            AiMemoryEntryRepository repository,
            WorkspaceAccessService workspaceAccessService,
            EntitlementService entitlementService) {
        this.repository = repository;
        this.workspaceAccessService = workspaceAccessService;
        this.entitlementService = entitlementService;
    }

    @Transactional(readOnly = true)
    public List<MemoryDtos.MemoryResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return repository.findByWorkspaceIdAndUserIdOrderByUpdatedAtDesc(workspaceId, userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MemoryDtos.MemoryResponse create(UUID userId, UUID workspaceId, MemoryDtos.CreateMemoryRequest req) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        int max = FeatureGate.maxAiMemoryEntries(entitlementService.planOf(userId));
        long existing = repository.findByWorkspaceIdAndUserIdOrderByUpdatedAtDesc(workspaceId, userId).size();
        if (existing >= max) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED, "AI memory limit reached for your plan (" + max + ")");
        }
        Instant now = Instant.now();
        AiMemoryEntry entry = new AiMemoryEntry(
                UUID.randomUUID(),
                userId,
                workspaceId,
                normalizeKind(req.kind()),
                req.content().trim(),
                normalizeSensitivity(req.sensitivity()),
                blankToNull(req.sourceRef()),
                Boolean.TRUE.equals(req.excludeFromAi()),
                req.expiresAt(),
                now);
        return toResponse(repository.save(entry));
    }

    @Transactional
    public MemoryDtos.MemoryResponse update(
            UUID userId, UUID workspaceId, UUID memoryId, MemoryDtos.UpdateMemoryRequest req) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        AiMemoryEntry entry = repository
                .findByIdAndWorkspaceIdAndUserId(memoryId, workspaceId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Memory entry not found"));
        entry.update(
                normalizeKind(req.kind()),
                req.content().trim(),
                normalizeSensitivity(req.sensitivity()),
                blankToNull(req.sourceRef()),
                Boolean.TRUE.equals(req.excludeFromAi()),
                req.expiresAt(),
                Instant.now());
        return toResponse(repository.save(entry));
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID memoryId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        AiMemoryEntry entry = repository
                .findByIdAndWorkspaceIdAndUserId(memoryId, workspaceId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Memory entry not found"));
        repository.delete(entry);
    }

    /** Permission-checked retrieval for AI assist — never crosses workspaces. */
    @Transactional(readOnly = true)
    public String contextBlock(UUID userId, UUID workspaceId, int limit) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        List<AiMemoryEntry> entries =
                repository.findRetrievable(workspaceId, userId, Instant.now()).stream()
                        .limit(Math.max(1, limit))
                        .toList();
        if (entries.isEmpty()) {
            return "";
        }
        return entries.stream()
                .map(e -> "- [" + e.getKind() + "] " + e.getContent())
                .collect(Collectors.joining("\n", "Trusted workspace memory:\n", "\n"));
    }

    private static String normalizeKind(String kind) {
        String k = kind.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        if (k.length() > 64) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "kind too long");
        }
        return k;
    }

    private static String normalizeSensitivity(String sensitivity) {
        if (sensitivity == null || sensitivity.isBlank()) {
            return "PERSONAL";
        }
        return sensitivity.trim().toUpperCase(Locale.ROOT);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private MemoryDtos.MemoryResponse toResponse(AiMemoryEntry e) {
        return new MemoryDtos.MemoryResponse(
                e.getId(),
                e.getWorkspaceId(),
                e.getKind(),
                e.getContent(),
                e.getSensitivity(),
                e.getSourceRef(),
                e.isExcludeFromAi(),
                e.getExpiresAt(),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }
}
