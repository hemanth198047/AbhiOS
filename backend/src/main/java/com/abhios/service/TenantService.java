package com.abhios.service;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.commercial.FeatureGate.Feature;
import com.abhios.domain.commercial.Tenant;
import com.abhios.domain.commercial.TenantMember;
import com.abhios.domain.commercial.TenantMemberRepository;
import com.abhios.domain.commercial.TenantRepository;
import com.abhios.domain.workspace.Workspace;
import com.abhios.domain.workspace.WorkspaceRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TenantMemberRepository tenantMemberRepository;
    private final WorkspaceRepository workspaceRepository;
    private final EntitlementService entitlementService;
    private final WorkspaceAccessService workspaceAccessService;

    public TenantService(
            TenantRepository tenantRepository,
            TenantMemberRepository tenantMemberRepository,
            WorkspaceRepository workspaceRepository,
            EntitlementService entitlementService,
            WorkspaceAccessService workspaceAccessService) {
        this.tenantRepository = tenantRepository;
        this.tenantMemberRepository = tenantMemberRepository;
        this.workspaceRepository = workspaceRepository;
        this.entitlementService = entitlementService;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional(readOnly = true)
    public List<CommercialDtos.TenantResponse> listForUser(UUID userId) {
        return tenantMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(m -> {
                    Tenant t = tenantRepository.findById(m.getTenantId()).orElse(null);
                    if (t == null) return null;
                    return new CommercialDtos.TenantResponse(t.getId(), t.getName(), t.getSlug(), m.getRole().name());
                })
                .filter(t -> t != null)
                .toList();
    }

    @Transactional
    public CommercialDtos.TenantResponse create(UUID userId, CommercialDtos.CreateTenantRequest req) {
        entitlementService.requireFeature(userId, Feature.TENANT_ORG);
        Instant now = Instant.now();
        String name = req.name().trim();
        String slug = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (slug.isBlank()) slug = "org";
        slug = slug + "-" + UUID.randomUUID().toString().substring(0, 6);
        if (tenantRepository.findBySlug(slug).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Tenant slug conflict");
        }
        Tenant tenant = tenantRepository.save(new Tenant(UUID.randomUUID(), name, slug, now));
        tenantMemberRepository.save(
                new TenantMember(UUID.randomUUID(), tenant.getId(), userId, TenantMember.Role.OWNER, now));
        return new CommercialDtos.TenantResponse(tenant.getId(), tenant.getName(), tenant.getSlug(), "OWNER");
    }

    @Transactional
    public void attachWorkspace(UUID userId, UUID tenantId, UUID workspaceId) {
        entitlementService.requireFeature(userId, Feature.TENANT_ORG);
        if (!tenantMemberRepository.existsByTenantIdAndUserId(tenantId, userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not a member of this organization");
        }
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        if (!workspace.getOwnerUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the workspace owner can attach it to an organization");
        }
        workspace.assignTenant(tenantId, Instant.now());
        workspaceRepository.save(workspace);
    }
}
