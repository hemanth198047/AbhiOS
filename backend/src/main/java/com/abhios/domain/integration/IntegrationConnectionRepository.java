package com.abhios.domain.integration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegrationConnectionRepository extends JpaRepository<IntegrationConnection, UUID> {
    List<IntegrationConnection> findByWorkspaceIdOrderByProviderKeyAsc(UUID workspaceId);

    Optional<IntegrationConnection> findByWorkspaceIdAndProviderKey(UUID workspaceId, String providerKey);
}
