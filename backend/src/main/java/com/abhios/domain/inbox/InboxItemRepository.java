package com.abhios.domain.inbox;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxItemRepository extends JpaRepository<InboxItem, UUID> {
    List<InboxItem> findByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, InboxStatus status);

    Optional<InboxItem> findByIdAndUserId(UUID id, UUID userId);

    long countByUserIdAndStatus(UUID userId, InboxStatus status);
}
