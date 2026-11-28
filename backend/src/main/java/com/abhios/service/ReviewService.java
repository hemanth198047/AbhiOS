package com.abhios.service;

import com.abhios.api.dto.TodayDtos;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.KeyResultRepository;
import com.abhios.domain.goal.MilestoneRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final TodayService todayService;
    private final WorkspaceAccessService workspaceAccessService;
    private final GoalRepository goalRepository;
    private final KeyResultRepository keyResultRepository;
    private final MilestoneRepository milestoneRepository;
    private final GoalService goalService;
    private final PrioritizationService prioritizationService;

    public ReviewService(
            TodayService todayService,
            WorkspaceAccessService workspaceAccessService,
            GoalRepository goalRepository,
            KeyResultRepository keyResultRepository,
            MilestoneRepository milestoneRepository,
            GoalService goalService,
            PrioritizationService prioritizationService) {
        this.todayService = todayService;
        this.workspaceAccessService = workspaceAccessService;
        this.goalRepository = goalRepository;
        this.keyResultRepository = keyResultRepository;
        this.milestoneRepository = milestoneRepository;
        this.goalService = goalService;
        this.prioritizationService = prioritizationService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> daily(UUID userId, List<UUID> workspaceIds) {
        TodayDtos.TodayResponse today = todayService.today(userId, workspaceIds);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "daily");
        payload.put(
                "prompts",
                List.of(
                        "Review calendar and deadlines.",
                        "Choose up to three priorities.",
                        "Check goals needing attention.",
                        "Process inbox if it is growing.",
                        "Protect at least one focus block."));
        payload.put("today", today);
        payload.put("suggestedPriorities", today.topPriorities().stream().limit(3).toList());
        return payload;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> weekly(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        List<Goal> active = goalRepository.findByWorkspaceIdAndStatus(workspaceId, GoalStatus.ACTIVE);
        List<Map<String, Object>> goalSummaries = new ArrayList<>();
        for (Goal goal : active) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("goal", goalService.toResponse(goal));
            row.put(
                    "keyResultCount",
                    keyResultRepository.findByGoalIdAndWorkspaceIdOrderByCreatedAtAsc(goal.getId(), workspaceId).size());
            row.put(
                    "milestoneCount",
                    milestoneRepository
                            .findByGoalIdAndWorkspaceIdOrderByDueAtAscCreatedAtAsc(goal.getId(), workspaceId)
                            .size());
            goalSummaries.add(row);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "weekly");
        payload.put(
                "prompts",
                List.of(
                        "Process inboxes.",
                        "Review active goals and key results.",
                        "Identify goals without next actions.",
                        "Plan the coming week realistically.",
                        "Note one improvement for next week."));
        payload.put("activeGoals", goalSummaries);
        payload.put("goalsNeedingAttention", prioritizationService.goalsNeedingAttention(userId, List.of(workspaceId)));
        return payload;
    }
}
