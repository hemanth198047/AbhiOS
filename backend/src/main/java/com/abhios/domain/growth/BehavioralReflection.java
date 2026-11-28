package com.abhios.domain.growth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "behavioral_reflections")
public class BehavioralReflection {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(nullable = false, length = 2000) private String situation;
    @Column(name = "trigger_text", length = 1000) private String triggerText;
    @Column(length = 200) private String emotion;
    @Column(length = 2000) private String behavior;
    @Column(length = 2000) private String consequence;
    @Column(name = "alternative_response", length = 2000) private String alternativeResponse;
    @Column(length = 2000) private String lesson;
    @Column(name = "future_intention", length = 2000) private String futureIntention;
    @Column(name = "exclude_from_ai", nullable = false) private boolean excludeFromAi;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected BehavioralReflection() {}

    public BehavioralReflection(
            UUID id,
            UUID workspaceId,
            UUID userId,
            String situation,
            String triggerText,
            String emotion,
            String behavior,
            String consequence,
            String alternativeResponse,
            String lesson,
            String futureIntention,
            boolean excludeFromAi,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.situation = situation;
        this.triggerText = triggerText;
        this.emotion = emotion;
        this.behavior = behavior;
        this.consequence = consequence;
        this.alternativeResponse = alternativeResponse;
        this.lesson = lesson;
        this.futureIntention = futureIntention;
        this.excludeFromAi = excludeFromAi;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getUserId() { return userId; }
    public String getSituation() { return situation; }
    public String getTriggerText() { return triggerText; }
    public String getEmotion() { return emotion; }
    public String getBehavior() { return behavior; }
    public String getConsequence() { return consequence; }
    public String getAlternativeResponse() { return alternativeResponse; }
    public String getLesson() { return lesson; }
    public String getFutureIntention() { return futureIntention; }
    public boolean isExcludeFromAi() { return excludeFromAi; }
    public Instant getCreatedAt() { return createdAt; }
}
