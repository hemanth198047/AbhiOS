package com.abhios.domain.commercial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "onboarding_progress")
public class OnboardingProgress {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "checklist_json", nullable = false, columnDefinition = "TEXT")
    private String checklistJson;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OnboardingProgress() {}

    public OnboardingProgress(UUID userId, String checklistJson, boolean completed, Instant updatedAt) {
        this.userId = userId;
        this.checklistJson = checklistJson;
        this.completed = completed;
        this.updatedAt = updatedAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getChecklistJson() {
        return checklistJson;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(String checklistJson, boolean completed, Instant now) {
        this.checklistJson = checklistJson;
        this.completed = completed;
        this.updatedAt = now;
    }
}
