package com.abhios.service;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.commercial.BillingProvider;
import com.abhios.commercial.FeatureGate;
import com.abhios.commercial.FeatureGate.Feature;
import com.abhios.domain.commercial.PlanCode;
import com.abhios.domain.commercial.Subscription;
import com.abhios.domain.commercial.SubscriptionRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntitlementService {

    private final SubscriptionRepository subscriptionRepository;
    private final BillingProvider billingProvider;

    public EntitlementService(SubscriptionRepository subscriptionRepository, List<BillingProvider> billingProviders) {
        this.subscriptionRepository = subscriptionRepository;
        this.billingProvider = billingProviders.stream()
                .filter(p -> "local".equals(p.id()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Local billing provider required"));
    }

    @Transactional
    public Subscription ensureSubscription(UUID userId) {
        return subscriptionRepository
                .findByOwnerUserId(userId)
                .orElseGet(() -> subscriptionRepository.save(Subscription.freeLocal(UUID.randomUUID(), userId, Instant.now())));
    }

    @Transactional(readOnly = true)
    public CommercialDtos.SubscriptionResponse getSubscription(UUID userId) {
        Subscription s = subscriptionRepository
                .findByOwnerUserId(userId)
                .orElseGet(() -> Subscription.freeLocal(UUID.randomUUID(), userId, Instant.now()));
        return toResponse(s);
    }

    @Transactional
    public CommercialDtos.SubscriptionResponse changePlan(UUID userId, String planRaw) {
        PlanCode plan;
        try {
            plan = PlanCode.valueOf(planRaw.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown plan");
        }
        ensureSubscription(userId);
        return toResponse(billingProvider.changePlan(userId, plan));
    }

    @Transactional(readOnly = true)
    public void requireFeature(UUID userId, Feature feature) {
        PlanCode plan = ensureSubscription(userId).getPlan();
        if (!FeatureGate.allows(plan, feature)) {
            throw new ApiException(
                    HttpStatus.PAYMENT_REQUIRED,
                    "Plan " + plan + " does not include " + feature + ". Upgrade in Settings → Plan.");
        }
    }

    @Transactional(readOnly = true)
    public PlanCode planOf(UUID userId) {
        return ensureSubscription(userId).getPlan();
    }

    private CommercialDtos.SubscriptionResponse toResponse(Subscription s) {
        List<String> features = FeatureGate.featuresFor(s.getPlan()).stream().map(Enum::name).sorted().toList();
        return new CommercialDtos.SubscriptionResponse(
                s.getPlan().name(),
                s.getStatus().name(),
                s.getBillingProvider(),
                s.getTrialEndsAt(),
                s.getCurrentPeriodEnd(),
                features,
                FeatureGate.maxWorkspaceMembers(s.getPlan()),
                FeatureGate.maxAiMemoryEntries(s.getPlan()));
    }
}
