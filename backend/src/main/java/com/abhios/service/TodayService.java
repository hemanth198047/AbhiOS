package com.abhios.service;

import com.abhios.api.dto.TodayDtos;
import com.abhios.domain.inbox.InboxItemRepository;
import com.abhios.domain.inbox.InboxStatus;
import com.abhios.domain.task.TaskRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodayService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final TaskRepository taskRepository;
    private final InboxItemRepository inboxItemRepository;
    private final WorkspaceAccessService workspaceAccessService;
    private final TaskService taskService;

    public TodayService(
            TaskRepository taskRepository,
            InboxItemRepository inboxItemRepository,
            WorkspaceAccessService workspaceAccessService,
            TaskService taskService) {
        this.taskRepository = taskRepository;
        this.inboxItemRepository = inboxItemRepository;
        this.workspaceAccessService = workspaceAccessService;
        this.taskService = taskService;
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
        if (selected.isEmpty()) {
            return new TodayDtos.TodayResponse(List.of(), List.of(), inboxItemRepository.countByUserIdAndStatus(userId, InboxStatus.OPEN));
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
        long inbox = inboxItemRepository.countByUserIdAndStatus(userId, InboxStatus.OPEN);
        return new TodayDtos.TodayResponse(dueToday, overdue, inbox);
    }
}
