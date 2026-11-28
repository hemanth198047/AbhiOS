package com.abhios.service;

import com.abhios.api.dto.CalendarDtos;
import com.abhios.api.dto.GoalDtos;
import com.abhios.api.dto.TodayDtos;
import com.abhios.domain.calendar.CalendarEventRepository;
import com.abhios.domain.inbox.InboxItemRepository;
import com.abhios.domain.inbox.InboxStatus;
import com.abhios.domain.task.TaskRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodayService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final TaskRepository taskRepository;
    private final InboxItemRepository inboxItemRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final TaskService taskService;
    private final PrioritizationService prioritizationService;
    private final CalendarService calendarService;
    private final ProService proService;

    public TodayService(
            TaskRepository taskRepository,
            InboxItemRepository inboxItemRepository,
            CalendarEventRepository calendarEventRepository,
            WorkspaceAccessService workspaceAccessService,
            TaskService taskService,
            PrioritizationService prioritizationService,
            CalendarService calendarService,
            ProService proService) {
        this.taskRepository = taskRepository;
        this.inboxItemRepository = inboxItemRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.workspaceAccessService = workspaceAccessService;
        this.taskService = taskService;
        this.prioritizationService = prioritizationService;
        this.calendarService = calendarService;
        this.proService = proService;
    }

    @Transactional(readOnly = true)
    public TodayDtos.TodayResponse today(UUID userId, List<UUID> workspaceIds) {
        List<UUID> allowed = workspaceAccessService.memberWorkspaceIds(userId);
        List<UUID> selected;
        if (workspaceIds == null || workspaceIds.isEmpty()) {
            selected = allowed;
        } else {
            selected = workspaceIds.stream().filter(allowed::contains).toList();
        }
        long inbox = inboxItemRepository.countByUserIdAndStatus(userId, InboxStatus.OPEN);
        CalendarDtos.CapacitySnapshot emptyCapacity =
                new CalendarDtos.CapacitySnapshot(0, 0, false, "No workspaces selected", List.of());
        if (selected.isEmpty()) {
            return new TodayDtos.TodayResponse(
                    List.of(), List.of(), List.of(), List.of(), List.of(), emptyCapacity, inbox, List.of());
        }

        LocalDate today = LocalDate.now(ZONE);
        Instant start = today.atStartOfDay(ZONE).toInstant();
        Instant end = today.plusDays(1).atStartOfDay(ZONE).toInstant();
        Instant now = Instant.now();

        var dueToday = taskRepository.findDueBetween(selected, start, end).stream()
                .map(taskService::toResponse)
                .toList();
        var overdue = taskRepository.findOverdue(selected, now).stream()
                .map(taskService::toResponse)
                .toList();

        List<GoalDtos.PriorityItem> top = new ArrayList<>();
        for (UUID workspaceId : selected) {
            top.addAll(prioritizationService.prioritize(userId, workspaceId));
        }
        top.sort((a, b) -> Double.compare(b.score(), a.score()));
        if (top.size() > 5) {
            top = top.subList(0, 5);
        }

        var goalsAttention = prioritizationService.goalsNeedingAttention(userId, selected);
        var events = calendarEventRepository.findOverlappingInWorkspaces(selected, start, end).stream()
                .map(calendarService::toResponse)
                .toList();
        var capacity = calendarService.capacity(userId, selected, today);
        var overdueCommitments = proService.overdueCommitments(userId, selected);
        return new TodayDtos.TodayResponse(
                dueToday, overdue, top, goalsAttention, events, capacity, inbox, overdueCommitments);
    }
}
