package com.abhios.service;

import com.abhios.api.dto.LifeDtos;
import com.abhios.domain.life.LifeArea;
import com.abhios.domain.life.LifeAreaItem;
import com.abhios.domain.life.LifeAreaItemRepository;
import com.abhios.domain.life.LifeAreaItemStatus;
import com.abhios.exception.ApiException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LifeAreaService {

    private final LifeAreaItemRepository repository;
    private final WorkspaceAccessService workspaceAccessService;

    public LifeAreaService(LifeAreaItemRepository repository, WorkspaceAccessService workspaceAccessService) {
        this.repository = repository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional(readOnly = true)
    public List<LifeDtos.LifeAreaItemResponse> list(UUID userId, UUID workspaceId, String area) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeArea lifeArea = parseArea(area);
        return repository.findByWorkspaceIdAndAreaOrderByUpdatedAtDesc(workspaceId, lifeArea).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LifeDtos.LifeAreaSummary summary(UUID userId, UUID workspaceId, String area) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeArea lifeArea = parseArea(area);
        List<LifeAreaItem> items = repository.findByWorkspaceIdAndAreaOrderByUpdatedAtDesc(workspaceId, lifeArea);
        long open = items.stream().filter(i -> i.getStatus() == LifeAreaItemStatus.OPEN).count();
        long done = items.stream().filter(i -> i.getStatus() == LifeAreaItemStatus.DONE).count();
        BigDecimal sum = items.stream()
                .map(LifeAreaItem::getAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String unit = items.stream()
                .map(LifeAreaItem::getUnit)
                .filter(u -> u != null && !u.isBlank())
                .findFirst()
                .orElse(lifeArea == LifeArea.FINANCE ? "INR" : null);
        return new LifeDtos.LifeAreaSummary(lifeArea.name(), open, done, sum, unit);
    }

    @Transactional
    public LifeDtos.LifeAreaItemResponse create(
            UUID userId, UUID workspaceId, String area, LifeDtos.CreateLifeAreaItemRequest req) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeArea lifeArea = parseArea(area);
        Instant now = Instant.now();
        LifeAreaItemStatus status = parseStatus(req.status() == null ? "OPEN" : req.status());
        LifeAreaItem item = new LifeAreaItem(
                UUID.randomUUID(),
                workspaceId,
                lifeArea,
                req.title().trim(),
                req.notes(),
                status,
                Boolean.TRUE.equals(req.excludeFromAi()),
                blankToNull(req.category()),
                req.amount(),
                blankToNull(req.unit()),
                req.dueAt(),
                req.recordedAt() == null ? now : req.recordedAt(),
                now);
        return toResponse(repository.save(item));
    }

    @Transactional
    public LifeDtos.LifeAreaItemResponse update(
            UUID userId, UUID workspaceId, UUID itemId, LifeDtos.UpdateLifeAreaItemRequest req) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeAreaItem item = repository
                .findByIdAndWorkspaceId(itemId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Life item not found"));
        item.update(
                req.title().trim(),
                req.notes(),
                parseStatus(req.status()),
                Boolean.TRUE.equals(req.excludeFromAi()),
                blankToNull(req.category()),
                req.amount(),
                blankToNull(req.unit()),
                req.dueAt(),
                req.recordedAt(),
                Instant.now());
        return toResponse(repository.save(item));
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID itemId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeAreaItem item = repository
                .findByIdAndWorkspaceId(itemId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Life item not found"));
        repository.delete(item);
    }

    private LifeArea parseArea(String area) {
        try {
            return LifeArea.valueOf(area.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown life area");
        }
    }

    private LifeAreaItemStatus parseStatus(String status) {
        try {
            return LifeAreaItemStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown status");
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private LifeDtos.LifeAreaItemResponse toResponse(LifeAreaItem i) {
        return new LifeDtos.LifeAreaItemResponse(
                i.getId(),
                i.getWorkspaceId(),
                i.getArea().name(),
                i.getTitle(),
                i.getNotes(),
                i.getStatus().name(),
                i.isExcludeFromAi(),
                i.getCategory(),
                i.getAmount(),
                i.getUnit(),
                i.getDueAt(),
                i.getRecordedAt(),
                i.getCreatedAt(),
                i.getUpdatedAt());
    }
}
