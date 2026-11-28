package com.abhios.domain.commercial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PlanCode plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SubscriptionStatus status;

    @Column(name = "billing_provider", nullable = false, length = 64)
    private String billingProvider;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Subscription() {}

    public static Subscription freeLocal(UUID id, UUID ownerUserId, Instant now) {
        Subscription s = new Subscription();
        s.id = id;
        s.ownerUserId = ownerUserId;
        s.plan = PlanCode.FREE;
        s.status = SubscriptionStatus.ACTIVE;
        s.billingProvider = "local";
        s.createdAt = now;
        s.updatedAt = now;
        return s;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public PlanCode getPlan() {
        return plan;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public String getBillingProvider() {
        return billingProvider;
    }

    public Instant getTrialEndsAt() {
        return trialEndsAt;
    }

    public Instant getCurrentPeriodEnd() {
        return currentPeriodEnd;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void changePlan(PlanCode plan, SubscriptionStatus status, Instant periodEnd, Instant now) {
        this.plan = plan;
        this.status = status;
        this.currentPeriodEnd = periodEnd;
        this.updatedAt = now;
    }
}
