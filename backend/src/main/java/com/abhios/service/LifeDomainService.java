package com.abhios.service;

import com.abhios.api.dto.GoalDtos;
import com.abhios.domain.lifedomain.LifeDomain;
import com.abhios.domain.lifedomain.LifeDomainRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LifeDomainService {

    private final LifeDomainRepository lifeDomainRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public LifeDomainService(LifeDomainRepository lifeDomainRepository, WorkspaceAccessService workspaceAccessService) {
        this.lifeDomainRepository = lifeDomainRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public GoalDtos.LifeDomainResponse create(UUID userId, UUID workspaceId, GoalDtos.CreateLifeDomainRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        int weight = request.importanceWeight() == null ? 5 : request.importanceWeight();
        int sort = (int) lifeDomainRepository.countByWorkspaceId(workspaceId);
        LifeDomain domain = new LifeDomain(
                UUID.randomUUID(), workspaceId, request.name().trim(), request.description(), weight, sort, now);
        lifeDomainRepository.save(domain);
        return toResponse(domain);
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.LifeDomainResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return lifeDomainRepository.findByWorkspaceIdOrderBySortOrderAscNameAsc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public GoalDtos.LifeDomainResponse update(
            UUID userId, UUID workspaceId, UUID domainId, GoalDtos.UpdateLifeDomainRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LifeDomain domain = lifeDomainRepository
                .findByIdAndWorkspaceId(domainId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Life domain not found"));
        domain.update(
                request.name().trim(),
                request.description(),
                request.importanceWeight() == null ? domain.getImportanceWeight() : request.importanceWeight(),
                request.sortOrder() == null ? domain.getSortOrder() : request.sortOrder(),
                Instant.now());
        return toResponse(domain);
    }

    @Transactional
    public List<GoalDtos.LifeDomainResponse> seedDefaults(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (lifeDomainRepository.countByWorkspaceId(workspaceId) > 0) {
            return list(userId, workspaceId);
        }
        Instant now = Instant.now();
        String[] defaults = {
            "Career", "Family", "Health", "Financial wellbeing", "Personal growth",
            "Learning", "Relationships", "Spirituality", "Recreation", "Contribution"
        };
        int i = 0;
        for (String name : defaults) {
            lifeDomainRepository.save(new LifeDomain(UUID.randomUUID(), workspaceId, name, null, 5, i++, now));
        }
        return list(userId, workspaceId);
    }

    public GoalDtos.LifeDomainResponse toResponse(LifeDomain d) {
        return new GoalDtos.LifeDomainResponse(
                d.getId(), d.getWorkspaceId(), d.getName(), d.getDescription(), d.getImportanceWeight(), d.getSortOrder());
    }
}
