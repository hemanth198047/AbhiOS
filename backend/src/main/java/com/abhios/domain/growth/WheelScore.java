package com.abhios.domain.growth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "wheel_scores")
public class WheelScore {
    @Id private UUID id;
    @Column(name = "assessment_id", nullable = false) private UUID assessmentId;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "domain_name", nullable = false, length = 120) private String domainName;
    @Column(nullable = false) private int score;

    protected WheelScore() {}

    public WheelScore(UUID id, UUID assessmentId, UUID workspaceId, String domainName, int score) {
        this.id = id;
        this.assessmentId = assessmentId;
        this.workspaceId = workspaceId;
        this.domainName = domainName;
        this.score = Math.max(1, Math.min(10, score));
    }

    public UUID getId() { return id; }
    public UUID getAssessmentId() { return assessmentId; }
    public UUID getWorkspaceId() { return workspaceId; }
    public String getDomainName() { return domainName; }
    public int getScore() { return score; }
}
