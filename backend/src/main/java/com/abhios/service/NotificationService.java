package com.abhios.service;

import com.abhios.api.dto.ProDtos;
import com.abhios.domain.habit.Habit;
import com.abhios.domain.habit.HabitLog;
import com.abhios.domain.habit.HabitLogRepository;
import com.abhios.domain.habit.HabitRepository;
import com.abhios.domain.task.Task;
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
public class NotificationService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final WorkspaceAccessService workspaceAccessService;
    private final TaskRepository taskRepository;
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final ProService proService;
    private final TaskService taskService;

    public NotificationService(
            WorkspaceAccessService workspaceAccessService,
            TaskRepository taskRepository,
            HabitRepository habitRepository,
            HabitLogRepository habitLogRepository,
            ProService proService,
            TaskService taskService) {
        this.workspaceAccessService = workspaceAccessService;
        this.taskRepository = taskRepository;
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
        this.proService = proService;
        this.taskService = taskService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> list(UUID userId, List<UUID> workspaceIds) {
        List<UUID> ids = resolveWorkspaces(userId, workspaceIds);
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZONE);
        List<Map<String, Object>> items = new ArrayList<>();

        if (!ids.isEmpty()) {
            for (Task t : taskRepository.findOverdue(ids, now)) {
                items.add(notification(
                        "overdue_task",
                        "Overdue: " + t.getTitle(),
                        "Due " + t.getDueAt(),
                        "/tasks",
                        t.getWorkspaceId(),
                        t.getId()));
            }
            for (UUID workspaceId : ids) {
                Set<UUID> doneToday = habitLogRepository.findByWorkspaceIdAndLoggedOn(workspaceId, today).stream()
                        .filter(HabitLog::isCompleted)
                        .map(HabitLog::getHabitId)
                        .collect(Collectors.toSet());
                for (Habit h : habitRepository.findByWorkspaceIdAndActiveTrueOrderByTitleAsc(workspaceId)) {
                    if (!doneToday.contains(h.getId())) {
                        items.add(notification(
                                "habit_due",
                                "Habit waiting: " + h.getTitle(),
                                "Not logged for today",
                                "/habits",
                                workspaceId,
                                h.getId()));
                    }
                }
            }
            for (ProDtos.CommitmentResponse c : proService.overdueCommitments(userId, ids)) {
                items.add(notification(
                        "overdue_commitment",
                        "Commitment overdue",
                        c.promiseText(),
                        "/pro",
                        c.workspaceId(),
                        c.id()));
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("count", items.size());
        payload.put("items", items);
        payload.put(
                "overdueTasks",
                ids.isEmpty()
                        ? List.of()
                        : taskRepository.findOverdue(ids, now).stream().map(taskService::toResponse).toList());
        return payload;
    }

    private List<UUID> resolveWorkspaces(UUID userId, List<UUID> workspaceIds) {
        List<UUID> member = workspaceAccessService.memberWorkspaceIds(userId);
        if (workspaceIds == null || workspaceIds.isEmpty()) {
            return member;
        }
        return workspaceIds.stream().filter(member::contains).toList();
    }

    private Map<String, Object> notification(
            String type, String title, String body, String href, UUID workspaceId, UUID entityId) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", type + ":" + entityId);
        row.put("type", type);
        row.put("title", title);
        row.put("body", body);
        row.put("href", href);
        row.put("workspaceId", workspaceId);
        row.put("entityId", entityId);
        row.put("createdAt", Instant.now().toString());
        return row;
    }
}
