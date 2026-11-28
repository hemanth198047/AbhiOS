package com.abhios.service;

import com.abhios.api.dto.GoalDtos;
import com.abhios.api.dto.TaskDtos;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.GoalTaskLinkRepository;
import com.abhios.domain.habit.Habit;
import com.abhios.domain.habit.HabitLog;
import com.abhios.domain.habit.HabitLogRepository;
import com.abhios.domain.habit.HabitRepository;
import com.abhios.domain.inbox.InboxItemRepository;
import com.abhios.domain.inbox.InboxStatus;
import com.abhios.domain.task.TaskRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutomationService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final WorkspaceAccessService workspaceAccessService;
    private final TaskRepository taskRepository;
    private final GoalRepository goalRepository;
    private final GoalTaskLinkRepository goalTaskLinkRepository;
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final InboxItemRepository inboxItemRepository;
    private final TaskService taskService;
    private final GoalService goalService;

    public AutomationService(
            WorkspaceAccessService workspaceAccessService,
            TaskRepository taskRepository,
            GoalRepository goalRepository,
            GoalTaskLinkRepository goalTaskLinkRepository,
            HabitRepository habitRepository,
            HabitLogRepository habitLogRepository,
            InboxItemRepository inboxItemRepository,
            TaskService taskService,
            GoalService goalService) {
        this.workspaceAccessService = workspaceAccessService;
        this.taskRepository = taskRepository;
        this.goalRepository = goalRepository;
        this.goalTaskLinkRepository = goalTaskLinkRepository;
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.inboxItemRepository = inboxItemRepository;
        this.taskService = taskService;
        this.goalService = goalService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> insights(UUID userId, List<UUID> workspaceIds) {
        List<UUID> ids = resolveWorkspaces(userId, workspaceIds);
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZONE);
        List<Map<String, Object>> rules = new ArrayList<>();

        long overdue = ids.isEmpty() ? 0 : taskRepository.findOverdue(ids, now).size();
        if (overdue > 0) {
            rules.add(rule(
                    "overdue_to_today",
                    "Surface overdue work on Today",
                    overdue + " overdue task(s) need attention",
                    "/"));
        }

        long openInbox = inboxItemRepository
                .findByUserIdAndStatusOrderByCreatedAtDesc(userId, InboxStatus.OPEN)
                .size();
        if (openInbox >= 5) {
            rules.add(rule(
                    "inbox_backlog",
                    "Process growing inbox",
                    openInbox + " open capture items waiting",
                    "/inbox"));
        }

        int orphanGoals = 0;
        for (UUID workspaceId : ids) {
            for (Goal g : goalRepository.findByWorkspaceIdAndStatus(workspaceId, GoalStatus.ACTIVE)) {
                if (goalTaskLinkRepository.findByGoalIdAndWorkspaceId(g.getId(), workspaceId).isEmpty()) {
                    orphanGoals++;
                }
            }
        }
        if (orphanGoals > 0) {
            rules.add(rule(
                    "goal_without_task",
                    "Goals need next actions",
                    orphanGoals + " active goal(s) have no linked task",
                    "/goals"));
        }

        int missedHabits = 0;
        for (UUID workspaceId : ids) {
            Set<UUID> doneToday = habitLogRepository.findByWorkspaceIdAndLoggedOn(workspaceId, today).stream()
                    .filter(HabitLog::isCompleted)
                    .map(HabitLog::getHabitId)
                    .collect(Collectors.toSet());
            for (Habit h : habitRepository.findByWorkspaceIdAndActiveTrueOrderByTitleAsc(workspaceId)) {
                if (!doneToday.contains(h.getId())) {
                    missedHabits++;
                }
            }
        }
        if (missedHabits > 0) {
            rules.add(rule(
                    "habit_miss_reminder",
                    "Daily habits waiting",
                    missedHabits + " habit(s) not logged today",
                    "/habits"));
        }

        List<TaskDtos.TaskResponse> overdueTasks = ids.isEmpty()
                ? List.of()
                : taskRepository.findOverdue(ids, now).stream().map(taskService::toResponse).toList();
        List<GoalDtos.GoalResponse> goalsWithoutTasks = new ArrayList<>();
        for (UUID workspaceId : ids) {
            for (Goal g : goalRepository.findByWorkspaceIdAndStatus(workspaceId, GoalStatus.ACTIVE)) {
                if (goalTaskLinkRepository.findByGoalIdAndWorkspaceId(g.getId(), workspaceId).isEmpty()) {
                    goalsWithoutTasks.add(goalService.toResponse(g));
                }
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("rules", rules);
        payload.put("overdueTasks", overdueTasks);
        payload.put("goalsWithoutTasks", goalsWithoutTasks);
        payload.put("openInboxCount", openInbox);
        payload.put("habitsWaitingToday", missedHabits);
        return payload;
    }

    private List<UUID> resolveWorkspaces(UUID userId, List<UUID> workspaceIds) {
        List<UUID> member = workspaceAccessService.memberWorkspaceIds(userId);
        if (workspaceIds == null || workspaceIds.isEmpty()) {
            return member;
        }
        return workspaceIds.stream().filter(member::contains).toList();
    }

    private Map<String, Object> rule(String key, String title, String detail, String href) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("key", key);
        row.put("title", title);
        row.put("detail", detail);
        row.put("href", href);
        return row;
    }
}
