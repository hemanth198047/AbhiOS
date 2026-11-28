package com.abhios.api.dto;

import com.abhios.domain.habit.HabitCadence;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public final class HabitDtos {
    private HabitDtos() {}

    public record CreateHabitRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 1000) String motivation,
            HabitCadence cadence,
            @Min(1) Integer targetPerPeriod) {}

    public record UpdateHabitRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 1000) String motivation,
            HabitCadence cadence,
            @Min(1) Integer targetPerPeriod,
            Boolean active) {}

    public record HabitResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String motivation,
            HabitCadence cadence,
            int targetPerPeriod,
            boolean active,
            long completionsLast7Days) {}

    public record LogHabitRequest(LocalDate loggedOn, Boolean completed, @Size(max = 1000) String note) {}

    public record HabitLogResponse(
            UUID id, UUID habitId, LocalDate loggedOn, boolean completed, String note) {}
}
