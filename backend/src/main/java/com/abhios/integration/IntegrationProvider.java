package com.abhios.integration;

/**
 * Optional, removable external capability. Core AbhiOS must work with all providers disabled.
 */
public interface IntegrationProvider {
    String key();

    String displayName();

    String description();

    /** Never requires another Abhi* product. */
    boolean optional();

    /** true for file/format adapters that need no OAuth. */
    boolean localOnly();
}
