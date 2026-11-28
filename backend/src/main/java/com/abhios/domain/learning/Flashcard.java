package com.abhios.domain.learning;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "flashcards")
public class Flashcard {
    @Id private UUID id;
    @Column(name = "workspace_id", nullable = false) private UUID workspaceId;
    @Column(name = "skill_id") private UUID skillId;
    @Column(name = "front_text", nullable = false, length = 2000) private String frontText;
    @Column(name = "back_text", nullable = false, length = 4000) private String backText;
    @Column(name = "ease_factor", nullable = false) private double easeFactor;
    @Column(name = "interval_days", nullable = false) private int intervalDays;
    @Column(nullable = false) private int repetitions;
    @Column(name = "due_on", nullable = false) private LocalDate dueOn;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Flashcard() {}

    public Flashcard(
            UUID id,
            UUID workspaceId,
            UUID skillId,
            String frontText,
            String backText,
            LocalDate dueOn,
            Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.skillId = skillId;
        this.frontText = frontText;
        this.backText = backText;
        this.easeFactor = 2.5;
        this.intervalDays = 0;
        this.repetitions = 0;
        this.dueOn = dueOn;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getWorkspaceId() { return workspaceId; }
    public UUID getSkillId() { return skillId; }
    public String getFrontText() { return frontText; }
    public String getBackText() { return backText; }
    public double getEaseFactor() { return easeFactor; }
    public int getIntervalDays() { return intervalDays; }
    public int getRepetitions() { return repetitions; }
    public LocalDate getDueOn() { return dueOn; }

    /** SM-2-inspired review: quality 0–5. */
    public void review(int quality, LocalDate today, Instant now) {
        int q = Math.max(0, Math.min(5, quality));
        if (q < 3) {
            this.repetitions = 0;
            this.intervalDays = 1;
        } else {
            if (this.repetitions == 0) {
                this.intervalDays = 1;
            } else if (this.repetitions == 1) {
                this.intervalDays = 6;
            } else {
                this.intervalDays = Math.max(1, (int) Math.round(this.intervalDays * this.easeFactor));
            }
            this.repetitions += 1;
        }
        this.easeFactor = Math.max(1.3, this.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)));
        this.dueOn = today.plusDays(this.intervalDays);
        this.updatedAt = now;
    }
}
