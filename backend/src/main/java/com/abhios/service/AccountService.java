package com.abhios.service;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.domain.user.UserAccount;
import com.abhios.domain.user.UserAccountRepository;
import com.abhios.domain.workspace.Workspace;
import com.abhios.domain.workspace.WorkspaceMemberRepository;
import com.abhios.domain.workspace.WorkspaceRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserAccountRepository userAccountRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final WorkspaceRepository workspaceRepository;
    private final EntitlementService entitlementService;
    private final ExportService exportService;

    public AccountService(
            UserAccountRepository userAccountRepository,
            WorkspaceMemberRepository workspaceMemberRepository,
            WorkspaceRepository workspaceRepository,
            EntitlementService entitlementService,
            ExportService exportService) {
        this.userAccountRepository = userAccountRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.workspaceRepository = workspaceRepository;
        this.entitlementService = entitlementService;
        this.exportService = exportService;
    }

    @Transactional(readOnly = true)
    public CommercialDtos.AccountProfileResponse profile(UUID userId) {
        UserAccount user = requireActive(userId);
        return new CommercialDtos.AccountProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getCreatedAt(),
                entitlementService.getSubscription(userId));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> exportAll(UUID userId) {
        UserAccount user = requireActive(userId);
        List<Map<String, Object>> workspaces = workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(m -> exportService.exportWorkspace(userId, m.getWorkspaceId()))
                .toList();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("exportedAt", Instant.now().toString());
        payload.put(
                "account",
                Map.of(
                        "userId", user.getId().toString(),
                        "email", user.getEmail(),
                        "displayName", user.getDisplayName()));
        payload.put("subscription", entitlementService.getSubscription(userId));
        payload.put("workspaces", workspaces);
        return payload;
    }

    @Transactional
    public void deleteAccount(UUID userId) {
        UserAccount user = requireActive(userId);
        Instant now = Instant.now();
        // Archive owned workspaces; membership rows cascade with user delete soft-state.
        for (var membership : workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId)) {
            Workspace ws = workspaceRepository.findById(membership.getWorkspaceId()).orElse(null);
            if (ws != null && userId.equals(ws.getOwnerUserId()) && !ws.isArchived()) {
                ws.archive(now);
                workspaceRepository.save(ws);
            }
        }
        user.markDeleted(now);
        userAccountRepository.save(user);
    }

    private UserAccount requireActive(UUID userId) {
        UserAccount user = userAccountRepository
                .findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.isDeleted()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Account deleted");
        }
        return user;
    }
}
