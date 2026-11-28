package com.abhios.service;

import com.abhios.domain.workspace.Workspace;
import com.abhios.domain.workspace.WorkspaceMemberRepository;
import com.abhios.domain.workspace.WorkspaceRepository;
import com.abhios.exception.ApiException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceAccessService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;

    public WorkspaceAccessService(
            WorkspaceRepository workspaceRepository, WorkspaceMemberRepository workspaceMemberRepository) {
        this.workspaceRepository = workspaceRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
    }

    public Workspace requireMembership(UUID workspaceId, UUID userId) {
        Workspace workspace = workspaceRepository
                .findByIdAndArchivedFalse(workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Workspace not found"));
        if (!workspaceMemberRepository.existsByWorkspaceIdAndUserId(workspaceId, userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not a member of this workspace");
        }
        return workspace;
    }

    public List<UUID> memberWorkspaceIds(UUID userId) {
        return workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(m -> m.getWorkspaceId())
                .toList();
    }
}
