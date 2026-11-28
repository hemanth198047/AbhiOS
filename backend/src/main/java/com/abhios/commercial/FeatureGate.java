package com.abhios.commercial;

import com.abhios.domain.commercial.PlanCode;
import java.util.EnumSet;
import java.util.Set;

/** Entitlement matrix kept separate from domain services. */
public final class FeatureGate {
    private FeatureGate() {}

    public enum Feature {
        WORKSPACE_INVITES,
        TENANT_ORG,
        OAUTH_CALENDAR,
        AI_MEMORY_EXTENDED,
        PRIORITY_SUPPORT
    }

    public static Set<Feature> featuresFor(PlanCode plan) {
        return switch (plan) {
            case FREE -> EnumSet.of(Feature.WORKSPACE_INVITES);
            case PRO -> EnumSet.of(Feature.WORKSPACE_INVITES, Feature.TENANT_ORG, Feature.AI_MEMORY_EXTENDED);
            case PREMIUM -> EnumSet.of(
                    Feature.WORKSPACE_INVITES,
                    Feature.TENANT_ORG,
                    Feature.OAUTH_CALENDAR,
                    Feature.AI_MEMORY_EXTENDED,
                    Feature.PRIORITY_SUPPORT);
        };
    }

    public static boolean allows(PlanCode plan, Feature feature) {
        return featuresFor(plan).contains(feature);
    }

    public static int maxWorkspaceMembers(PlanCode plan) {
        return switch (plan) {
            case FREE -> 3;
            case PRO -> 25;
            case PREMIUM -> 250;
        };
    }

    public static int maxAiMemoryEntries(PlanCode plan) {
        return switch (plan) {
            case FREE -> 50;
            case PRO -> 500;
            case PREMIUM -> 5000;
        };
    }
}
