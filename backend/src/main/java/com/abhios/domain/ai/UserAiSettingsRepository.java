package com.abhios.domain.ai;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAiSettingsRepository extends JpaRepository<UserAiSettings, UUID> {}
