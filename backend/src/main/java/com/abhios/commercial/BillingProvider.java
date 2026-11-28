package com.abhios.commercial;

import com.abhios.domain.commercial.PlanCode;
import com.abhios.domain.commercial.Subscription;
import java.util.UUID;

/**
 * Payment-provider adapter. Core product never depends on a specific PSP.
 * Local/self-hosted deployments use {@link LocalBillingProvider} (no card charges).
 */
public interface BillingProvider {
    String id();

    Subscription changePlan(UUID ownerUserId, PlanCode plan);
}
