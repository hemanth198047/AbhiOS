package com.abhios.service;

import com.abhios.api.dto.WorkspaceDtos;
import com.abhios.domain.workspace.Workspace;
import com.abhios.domain.workspace.WorkspaceMember;
import com.abhios.domain.workspace.WorkspaceMemberRepository;
import com.abhios.domain.workspace.WorkspaceRepository;
import com.abhios.domain.workspace.WorkspaceRole;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            WorkspaceMemberRepository workspaceMemberRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.workspaceRepository = workspaceRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public WorkspaceDtos.WorkspaceResponse create(UUID userId, WorkspaceDtos.CreateWorkspaceRequest request) {
        Instant now = Instant.now();
        String name = request.name().trim();
        String slug = slugify(name) + "-" + UUID.randomUUID().toString().substring(0, 8);
        Workspace workspace = new Workspace(
                UUID.randomUUID(),
                userId,
                name,
                slug,
                request.description(),
                request.color() == null ? "#2F6F68" : request.color(),
                now);
        workspaceRepository.save(workspace);
        workspaceMemberRepository.save(
                new WorkspaceMember(UUID.randomUUID(), workspace.getId(), userId, WorkspaceRole.OWNER, now));
        return toResponse(workspace);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceDtos.WorkspaceResponse> listForUser(UUID userId) {
        return workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(m -> workspaceRepository.findByIdAndArchivedFalse(m.getWorkspaceId()).orElse(null))
                .filter(w -> w != null)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceDtos.WorkspaceResponse get(UUID userId, UUID workspaceId) {
        return toResponse(workspaceAccessService.requireMembership(workspaceId, userId));
    }

    @Transactional
    public WorkspaceDtos.WorkspaceResponse update(
            UUID userId, UUID workspaceId, WorkspaceDtos.UpdateWorkspaceRequest request) {
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        WorkspaceMember member = workspaceMemberRepository
                .findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Not a member of this workspace"));
        if (member.getRole() != WorkspaceRole.OWNER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only workspace owners can update the workspace");
        }
        Instant now = Instant.now();
        workspace.updateDetails(request.name().trim(), request.description(), request.color(), now);
        if (Boolean.TRUE.equals(request.archived())) {
            workspace.archive(now);
        }
        return toResponse(workspace);
    }

    private WorkspaceDtos.WorkspaceResponse toResponse(Workspace w) {
        return new WorkspaceDtos.WorkspaceResponse(
                w.getId(), w.getName(), w.getSlug(), w.getDescription(), w.getColor(), w.isArchived(), w.getCreatedAt());
    }

    static String slugify(String name) {
        String slug = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return slug.isBlank() ? "workspace" : slug;
    }
}
