package com.abhios.service;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.commercial.FeatureGate;
import com.abhios.commercial.FeatureGate.Feature;
import com.abhios.domain.commercial.WorkspaceInvite;
import com.abhios.domain.commercial.WorkspaceInviteRepository;
import com.abhios.domain.user.UserAccount;
import com.abhios.domain.user.UserAccountRepository;
import com.abhios.domain.workspace.WorkspaceMember;
import com.abhios.domain.workspace.WorkspaceMemberRepository;
import com.abhios.domain.workspace.WorkspaceRole;
import com.abhios.exception.ApiException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InviteService {

    private final WorkspaceInviteRepository inviteRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final UserAccountRepository userAccountRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final EntitlementService entitlementService;
    private final SecureRandom random = new SecureRandom();

    public InviteService(
            WorkspaceInviteRepository inviteRepository,
            WorkspaceMemberRepository memberRepository,
            UserAccountRepository userAccountRepository,
            WorkspaceAccessService workspaceAccessService,
            EntitlementService entitlementService) {
        this.inviteRepository = inviteRepository;
        this.memberRepository = memberRepository;
        this.userAccountRepository = userAccountRepository;
        this.workspaceAccessService = workspaceAccessService;
        this.entitlementService = entitlementService;
    }

    @Transactional
    public CommercialDtos.InviteResponse invite(
            UUID userId, UUID workspaceId, CommercialDtos.InviteRequest req) {
        entitlementService.requireFeature(userId, Feature.WORKSPACE_INVITES);
        workspaceAccessService.requireMembership(workspaceId, userId);
        long memberCount = memberRepository.countByWorkspaceId(workspaceId);
        int max = FeatureGate.maxWorkspaceMembers(entitlementService.planOf(userId));
        if (memberCount >= max) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED, "Member limit reached for your plan (" + max + ")");
        }
        WorkspaceRole role = WorkspaceRole.MEMBER;
        if (req.role() != null && !req.role().isBlank()) {
            try {
                role = WorkspaceRole.valueOf(req.role().trim().toUpperCase(Locale.ROOT));
            } catch (Exception e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid role");
            }
            if (role == WorkspaceRole.OWNER) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot invite as OWNER");
            }
        }
        Instant now = Instant.now();
        String token = HexFormat.of().formatHex(random.generateSeed(24));
        WorkspaceInvite invite = inviteRepository.save(new WorkspaceInvite(
                UUID.randomUUID(),
                workspaceId,
                req.email().trim().toLowerCase(Locale.ROOT),
                role,
                token,
                userId,
                now.plus(14, ChronoUnit.DAYS),
                now));
        return toResponse(invite);
    }

    @Transactional(readOnly = true)
    public List<CommercialDtos.InviteResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return inviteRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CommercialDtos.InviteResponse accept(UUID userId, String token) {
        WorkspaceInvite invite = inviteRepository
                .findByToken(token.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Invite not found"));
        if (invite.getAcceptedAt() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Invite already accepted");
        }
        if (invite.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invite expired");
        }
        UserAccount user = userAccountRepository
                .findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (!user.getEmail().equalsIgnoreCase(invite.getEmail())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invite email does not match signed-in user");
        }
        if (memberRepository.existsByWorkspaceIdAndUserId(invite.getWorkspaceId(), userId)) {
            invite.accept(Instant.now());
            return toResponse(invite);
        }
        long memberCount = memberRepository.countByWorkspaceId(invite.getWorkspaceId());
        int max = FeatureGate.maxWorkspaceMembers(entitlementService.planOf(invite.getInvitedBy()));
        if (memberCount >= max) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED, "Workspace member limit reached");
        }
        Instant now = Instant.now();
        memberRepository.save(new WorkspaceMember(
                UUID.randomUUID(), invite.getWorkspaceId(), userId, invite.getRole(), now));
        invite.accept(now);
        return toResponse(inviteRepository.save(invite));
    }

    private CommercialDtos.InviteResponse toResponse(WorkspaceInvite i) {
        return new CommercialDtos.InviteResponse(
                i.getId(),
                i.getWorkspaceId(),
                i.getEmail(),
                i.getRole().name(),
                i.getToken(),
                i.getExpiresAt(),
                i.getAcceptedAt());
    }
}
