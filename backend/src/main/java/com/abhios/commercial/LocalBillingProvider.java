package com.abhios.commercial;

import com.abhios.domain.commercial.PlanCode;
import com.abhios.domain.commercial.Subscription;
import com.abhios.domain.commercial.SubscriptionRepository;
import com.abhios.domain.commercial.SubscriptionStatus;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LocalBillingProvider implements BillingProvider {

    private final SubscriptionRepository subscriptionRepository;

    public LocalBillingProvider(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public String id() {
        return "local";
    }

    @Override
    @Transactional
    public Subscription changePlan(UUID ownerUserId, PlanCode plan) {
        Subscription sub = subscriptionRepository
                .findByOwnerUserId(ownerUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));
        Instant now = Instant.now();
        Instant periodEnd = plan == PlanCode.FREE ? null : now.plus(30, ChronoUnit.DAYS);
        sub.changePlan(plan, SubscriptionStatus.ACTIVE, periodEnd, now);
        return subscriptionRepository.save(sub);
    }
}
