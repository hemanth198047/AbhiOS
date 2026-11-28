package com.abhios.domain.habit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "habit_logs")
public class HabitLog {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "habit_id", nullable = false)
    private UUID habitId;

    @Column(name = "logged_on", nullable = false)
    private LocalDate loggedOn;

    @Column(nullable = false)
    private boolean completed;

    @Column(length = 1000)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected HabitLog() {}

    public HabitLog(
            UUID id, UUID workspaceId, UUID habitId, LocalDate loggedOn, boolean completed, String note, Instant createdAt) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.habitId = habitId;
        this.loggedOn = loggedOn;
        this.completed = completed;
        this.note = note;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getHabitId() {
        return habitId;
    }

    public LocalDate getLoggedOn() {
        return loggedOn;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void mark(boolean completed, String note) {
        this.completed = completed;
        this.note = note;
    }
}
