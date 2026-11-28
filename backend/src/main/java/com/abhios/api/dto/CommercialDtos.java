package com.abhios.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CommercialDtos {
    private CommercialDtos() {}

    public record SubscriptionResponse(
            String plan,
            String status,
            String billingProvider,
            Instant trialEndsAt,
            Instant currentPeriodEnd,
            List<String> features,
            int maxWorkspaceMembers,
            int maxAiMemoryEntries) {}

    public record ChangePlanRequest(@NotBlank String plan) {}

    public record TenantResponse(UUID id, String name, String slug, String role) {}

    public record CreateTenantRequest(@NotBlank @Size(max = 160) String name) {}

    public record InviteRequest(@NotBlank @Email String email, String role) {}

    public record InviteResponse(
            UUID id, UUID workspaceId, String email, String role, String token, Instant expiresAt, Instant acceptedAt) {}

    public record AcceptInviteRequest(@NotBlank String token) {}

    public record OnboardingStep(String key, String label, boolean done) {}

    public record OnboardingResponse(boolean completed, List<OnboardingStep> steps) {}

    public record AccountProfileResponse(
            UUID userId, String email, String displayName, Instant createdAt, SubscriptionResponse subscription) {}
}
