package com.abhios.service;

import com.abhios.api.dto.GoalDtos;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.GoalTaskLink;
import com.abhios.domain.goal.GoalTaskLinkRepository;
import com.abhios.domain.task.Task;
import com.abhios.domain.task.TaskPriority;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.task.TaskStatus;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Deterministic, explainable task scoring. No LLM / paid AI.
 */
@Service
public class PrioritizationService {

    private final WorkspaceAccessService workspaceAccessService;
    private final TaskRepository taskRepository;
    private final GoalTaskLinkRepository goalTaskLinkRepository;
    private final GoalRepository goalRepository;
    private final TaskService taskService;
    private final GoalService goalService;

    public PrioritizationService(
            WorkspaceAccessService workspaceAccessService,
            TaskRepository taskRepository,
            GoalTaskLinkRepository goalTaskLinkRepository,
            GoalRepository goalRepository,
            TaskService taskService,
            GoalService goalService) {
        this.workspaceAccessService = workspaceAccessService;
        this.taskRepository = taskRepository;
        this.goalTaskLinkRepository = goalTaskLinkRepository;
        this.goalRepository = goalRepository;
        this.taskService = taskService;
        this.goalService = goalService;
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.PriorityItem> prioritize(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        List<Task> openTasks = taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(workspaceId).stream()
                .filter(t -> t.getStatus() != TaskStatus.DONE && t.getStatus() != TaskStatus.CANCELLED)
                .toList();

        List<Goal> activeGoals = goalRepository.findByWorkspaceIdAndStatus(workspaceId, GoalStatus.ACTIVE);
        Set<UUID> activeGoalIds = activeGoals.stream().map(Goal::getId).collect(Collectors.toSet());
        Map<UUID, List<UUID>> taskToGoals = new HashMap<>();
        if (!activeGoalIds.isEmpty()) {
            for (GoalTaskLink link : goalTaskLinkRepository.findByWorkspaceIdAndGoalIdIn(workspaceId, activeGoalIds)) {
                taskToGoals.computeIfAbsent(link.getTaskId(), k -> new ArrayList<>()).add(link.getGoalId());
            }
        }

        List<GoalDtos.PriorityItem> items = new ArrayList<>();
        for (Task task : openTasks) {
            List<String> reasons = new ArrayList<>();
            double score = 0;

            int priorityPoints = switch (task.getPriority() == null ? TaskPriority.NONE : task.getPriority()) {
                case URGENT -> 40;
                case HIGH -> 30;
                case MEDIUM -> 18;
                case LOW -> 8;
                case NONE -> 4;
            };
            score += priorityPoints;
            reasons.add("Priority " + task.getPriority() + " (+" + priorityPoints + ")");

            if (task.getDueAt() != null) {
                long hours = Duration.between(now, task.getDueAt()).toHours();
                int duePoints;
                if (hours < 0) {
                    duePoints = 35;
                    reasons.add("Overdue (+35)");
                } else if (hours <= 24) {
                    duePoints = 28;
                    reasons.add("Due within 24h (+28)");
                } else if (hours <= 72) {
                    duePoints = 18;
                    reasons.add("Due within 3 days (+18)");
                } else if (hours <= 168) {
                    duePoints = 10;
                    reasons.add("Due within a week (+10)");
                } else {
                    duePoints = 3;
                    reasons.add("Has due date (+3)");
                }
                score += duePoints;
            } else {
                reasons.add("No due date (+0)");
            }

            List<UUID> linked = taskToGoals.getOrDefault(task.getId(), List.of());
            if (!linked.isEmpty()) {
                int goalPoints = Math.min(25, 12 + linked.size() * 4);
                score += goalPoints;
                reasons.add("Linked to " + linked.size() + " active goal(s) (+" + goalPoints + ")");
            } else {
                reasons.add("Not linked to an active goal (+0)");
            }

            if (task.getStatus() == TaskStatus.WAITING) {
                score -= 8;
                reasons.add("Waiting status (−8)");
            }

            items.add(new GoalDtos.PriorityItem(taskService.toResponse(task), score, reasons, linked));
        }

        items.sort(Comparator.comparingDouble(GoalDtos.PriorityItem::score).reversed());
        return items;
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.GoalAttentionItem> goalsNeedingAttention(UUID userId, List<UUID> workspaceIds) {
        List<UUID> allowed = workspaceAccessService.memberWorkspaceIds(userId);
        List<UUID> selected = (workspaceIds == null || workspaceIds.isEmpty())
                ? allowed
                : workspaceIds.stream().filter(allowed::contains).toList();
        if (selected.isEmpty()) {
            return List.of();
        }

        Instant now = Instant.now();
        List<GoalDtos.GoalAttentionItem> attention = new ArrayList<>();
        for (UUID workspaceId : selected) {
            List<Goal> active = goalRepository.findByWorkspaceIdAndStatus(workspaceId, GoalStatus.ACTIVE);
            for (Goal goal : active) {
                long links = goalTaskLinkRepository.countByGoalIdAndWorkspaceId(goal.getId(), workspaceId);
                if (links == 0) {
                    attention.add(new GoalDtos.GoalAttentionItem(
                            goalService.toResponse(goal), "Active goal has no linked tasks"));
                    continue;
                }
                if (goal.getTargetAt() != null) {
                    long days = Duration.between(now, goal.getTargetAt()).toDays();
                    if (days < 0) {
                        attention.add(new GoalDtos.GoalAttentionItem(
                                goalService.toResponse(goal), "Target date has passed"));
                    } else if (days <= 14) {
                        attention.add(new GoalDtos.GoalAttentionItem(
                                goalService.toResponse(goal), "Target date within 14 days"));
                    }
                }
            }
        }
        // de-dupe by goal id while preserving order
        Set<UUID> seen = new HashSet<>();
        List<GoalDtos.GoalAttentionItem> unique = new ArrayList<>();
        for (GoalDtos.GoalAttentionItem item : attention) {
            if (seen.add(item.goal().id())) {
                unique.add(item);
            }
        }
        return unique;
    }
}
