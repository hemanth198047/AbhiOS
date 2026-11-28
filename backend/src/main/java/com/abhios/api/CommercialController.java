package com.abhios.api;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.AccountService;
import com.abhios.service.EntitlementService;
import com.abhios.service.InviteService;
import com.abhios.service.OnboardingService;
import com.abhios.service.TenantService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CommercialController {

    private final EntitlementService entitlementService;
    private final TenantService tenantService;
    private final InviteService inviteService;
    private final OnboardingService onboardingService;
    private final AccountService accountService;

    public CommercialController(
            EntitlementService entitlementService,
            TenantService tenantService,
            InviteService inviteService,
            OnboardingService onboardingService,
            AccountService accountService) {
        this.entitlementService = entitlementService;
        this.tenantService = tenantService;
        this.inviteService = inviteService;
        this.onboardingService = onboardingService;
        this.accountService = accountService;
    }

    @GetMapping("/account/me")
    public CommercialDtos.AccountProfileResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        return accountService.profile(principal.getId());
    }

    @GetMapping("/account/export")
    public Map<String, Object> exportAccount(@AuthenticationPrincipal UserPrincipal principal) {
        return accountService.exportAll(principal.getId());
    }

    @PostMapping("/account/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@AuthenticationPrincipal UserPrincipal principal) {
        accountService.deleteAccount(principal.getId());
    }

    @GetMapping("/billing/subscription")
    public CommercialDtos.SubscriptionResponse subscription(@AuthenticationPrincipal UserPrincipal principal) {
        return entitlementService.getSubscription(principal.getId());
    }

    @PostMapping("/billing/plan")
    public CommercialDtos.SubscriptionResponse changePlan(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CommercialDtos.ChangePlanRequest body) {
        return entitlementService.changePlan(principal.getId(), body.plan());
    }

    @GetMapping("/tenants")
    public List<CommercialDtos.TenantResponse> tenants(@AuthenticationPrincipal UserPrincipal principal) {
        return tenantService.listForUser(principal.getId());
    }

    @PostMapping("/tenants")
    public CommercialDtos.TenantResponse createTenant(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CommercialDtos.CreateTenantRequest body) {
        return tenantService.create(principal.getId(), body);
    }

    @PostMapping("/tenants/{tenantId}/workspaces/{workspaceId}/attach")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void attachWorkspace(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID tenantId,
            @PathVariable UUID workspaceId) {
        tenantService.attachWorkspace(principal.getId(), tenantId, workspaceId);
    }

    @GetMapping("/workspaces/{workspaceId}/invites")
    public List<CommercialDtos.InviteResponse> listInvites(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return inviteService.list(principal.getId(), workspaceId);
    }

    @PostMapping("/workspaces/{workspaceId}/invites")
    public CommercialDtos.InviteResponse invite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody CommercialDtos.InviteRequest body) {
        return inviteService.invite(principal.getId(), workspaceId, body);
    }

    @PostMapping("/invites/accept")
    public CommercialDtos.InviteResponse acceptInvite(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CommercialDtos.AcceptInviteRequest body) {
        return inviteService.accept(principal.getId(), body.token());
    }

    @GetMapping("/onboarding")
    public CommercialDtos.OnboardingResponse onboarding(@AuthenticationPrincipal UserPrincipal principal) {
        return onboardingService.status(principal.getId());
    }

    @PostMapping("/onboarding/dismiss")
    public CommercialDtos.OnboardingResponse dismissOnboarding(@AuthenticationPrincipal UserPrincipal principal) {
        return onboardingService.dismiss(principal.getId());
    }
}
