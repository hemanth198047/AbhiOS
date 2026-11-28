package com.abhios.domain.habit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "habits")
public class Habit {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String motivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private HabitCadence cadence;

    @Column(name = "target_per_period", nullable = false)
    private int targetPerPeriod;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Habit() {}

    public Habit(
            UUID id, UUID workspaceId, String title, String motivation, HabitCadence cadence, int targetPerPeriod, Instant now) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.motivation = motivation;
        this.cadence = cadence == null ? HabitCadence.DAILY : cadence;
        this.targetPerPeriod = Math.max(1, targetPerPeriod);
        this.active = true;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTitle() {
        return title;
    }

    public String getMotivation() {
        return motivation;
    }

    public HabitCadence getCadence() {
        return cadence;
    }

    public int getTargetPerPeriod() {
        return targetPerPeriod;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(String title, String motivation, HabitCadence cadence, int targetPerPeriod, boolean active, Instant now) {
        this.title = title;
        this.motivation = motivation;
        if (cadence != null) {
            this.cadence = cadence;
        }
        this.targetPerPeriod = Math.max(1, targetPerPeriod);
        this.active = active;
        this.updatedAt = now;
    }
}
