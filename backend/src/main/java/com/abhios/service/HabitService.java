package com.abhios.service;

import com.abhios.api.dto.HabitDtos;
import com.abhios.domain.habit.Habit;
import com.abhios.domain.habit.HabitCadence;
import com.abhios.domain.habit.HabitLog;
import com.abhios.domain.habit.HabitLogRepository;
import com.abhios.domain.habit.HabitRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HabitService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public HabitService(
            HabitRepository habitRepository,
            HabitLogRepository habitLogRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public HabitDtos.HabitResponse create(UUID userId, UUID workspaceId, HabitDtos.CreateHabitRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Habit habit = new Habit(
                UUID.randomUUID(),
                workspaceId,
                request.title().trim(),
                request.motivation(),
                request.cadence() == null ? HabitCadence.DAILY : request.cadence(),
                request.targetPerPeriod() == null ? 1 : request.targetPerPeriod(),
                now);
        habitRepository.save(habit);
        return toResponse(habit);
    }

    @Transactional(readOnly = true)
    public List<HabitDtos.HabitResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return habitRepository.findByWorkspaceIdOrderByTitleAsc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public HabitDtos.HabitResponse update(
            UUID userId, UUID workspaceId, UUID habitId, HabitDtos.UpdateHabitRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Habit habit = requireHabit(workspaceId, habitId);
        habit.update(
                request.title().trim(),
                request.motivation(),
                request.cadence(),
                request.targetPerPeriod() == null ? habit.getTargetPerPeriod() : request.targetPerPeriod(),
                request.active() == null || request.active(),
                Instant.now());
        return toResponse(habit);
    }

    @Transactional
    public HabitDtos.HabitLogResponse log(
            UUID userId, UUID workspaceId, UUID habitId, HabitDtos.LogHabitRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireHabit(workspaceId, habitId);
        LocalDate day = request.loggedOn() == null ? LocalDate.now(ZONE) : request.loggedOn();
        boolean completed = request.completed() == null || request.completed();
        HabitLog log = habitLogRepository
                .findByHabitIdAndLoggedOnAndWorkspaceId(habitId, day, workspaceId)
                .orElseGet(() -> new HabitLog(UUID.randomUUID(), workspaceId, habitId, day, completed, request.note(), Instant.now()));
        log.mark(completed, request.note());
        habitLogRepository.save(log);
        return new HabitDtos.HabitLogResponse(log.getId(), log.getHabitId(), log.getLoggedOn(), log.isCompleted(), log.getNote());
    }

    @Transactional(readOnly = true)
    public List<HabitDtos.HabitLogResponse> todayLogs(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LocalDate today = LocalDate.now(ZONE);
        return habitLogRepository.findByWorkspaceIdAndLoggedOn(workspaceId, today).stream()
                .map(l -> new HabitDtos.HabitLogResponse(
                        l.getId(), l.getHabitId(), l.getLoggedOn(), l.isCompleted(), l.getNote()))
                .toList();
    }

    private Habit requireHabit(UUID workspaceId, UUID habitId) {
        return habitRepository
                .findByIdAndWorkspaceId(habitId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Habit not found"));
    }

    private HabitDtos.HabitResponse toResponse(Habit habit) {
        LocalDate end = LocalDate.now(ZONE);
        LocalDate start = end.minusDays(6);
        long completions = habitLogRepository.countByHabitIdAndWorkspaceIdAndCompletedTrueAndLoggedOnBetween(
                habit.getId(), habit.getWorkspaceId(), start, end);
        return new HabitDtos.HabitResponse(
                habit.getId(),
                habit.getWorkspaceId(),
                habit.getTitle(),
                habit.getMotivation(),
                habit.getCadence(),
                habit.getTargetPerPeriod(),
                habit.isActive(),
                completions);
    }
}
