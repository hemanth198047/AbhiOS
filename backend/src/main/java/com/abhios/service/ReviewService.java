package com.abhios.service;

import com.abhios.api.dto.JournalDtos;
import com.abhios.api.dto.TodayDtos;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.KeyResultRepository;
import com.abhios.domain.goal.MilestoneRepository;
import com.abhios.domain.journal.JournalEntryType;
import com.abhios.exception.ApiException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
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
    private final JournalService journalService;

    public ReviewService(
            TodayService todayService,
            WorkspaceAccessService workspaceAccessService,
            GoalRepository goalRepository,
            KeyResultRepository keyResultRepository,
            MilestoneRepository milestoneRepository,
            GoalService goalService,
            PrioritizationService prioritizationService,
            JournalService journalService) {
        this.todayService = todayService;
        this.workspaceAccessService = workspaceAccessService;
        this.goalRepository = goalRepository;
        this.keyResultRepository = keyResultRepository;
        this.milestoneRepository = milestoneRepository;
        this.goalService = goalService;
        this.prioritizationService = prioritizationService;
        this.journalService = journalService;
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

    @Transactional
    public Map<String, Object> save(UUID userId, String type, UUID workspaceId, String answers) {
        if (workspaceId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "workspaceId required to save a review");
        }
        String kind = type == null ? "daily" : type.trim().toLowerCase(Locale.ROOT);
        String title = "weekly".equals(kind) ? "Weekly review" : "Daily review";
        JournalDtos.JournalResponse entry = journalService.create(
                userId,
                workspaceId,
                new JournalDtos.CreateJournalRequest(
                        JournalEntryType.REVIEW, title, answers.trim(), null, true));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("saved", true);
        payload.put("type", kind);
        payload.put("entryId", entry.id());
        return payload;
    }
}
