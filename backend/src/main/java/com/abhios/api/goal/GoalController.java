package com.abhios.api.goal;

import com.abhios.api.dto.GoalDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.GoalService;
import com.abhios.service.PrioritizationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}")
public class GoalController {

    private final GoalService goalService;
    private final PrioritizationService prioritizationService;

    public GoalController(GoalService goalService, PrioritizationService prioritizationService) {
        this.goalService = goalService;
        this.prioritizationService = prioritizationService;
    }

    @GetMapping("/goals")
    public List<GoalDtos.GoalResponse> listGoals(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return goalService.list(principal.getId(), workspaceId);
    }

    @PostMapping("/goals")
    public GoalDtos.GoalResponse createGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody GoalDtos.CreateGoalRequest request) {
        return goalService.create(principal.getId(), workspaceId, request);
    }

    @GetMapping("/goals/{goalId}")
    public GoalDtos.GoalResponse getGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId) {
        return goalService.get(principal.getId(), workspaceId, goalId);
    }

    @PutMapping("/goals/{goalId}")
    public GoalDtos.GoalResponse updateGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId,
            @Valid @RequestBody GoalDtos.UpdateGoalRequest request) {
        return goalService.update(principal.getId(), workspaceId, goalId, request);
    }

    @GetMapping("/goals/{goalId}/key-results")
    public List<GoalDtos.KeyResultResponse> listKeyResults(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId) {
        return goalService.listKeyResults(principal.getId(), workspaceId, goalId);
    }

    @PostMapping("/goals/{goalId}/key-results")
    public GoalDtos.KeyResultResponse addKeyResult(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId,
            @Valid @RequestBody GoalDtos.CreateKeyResultRequest request) {
        return goalService.addKeyResult(principal.getId(), workspaceId, goalId, request);
    }

    @PutMapping("/key-results/{keyResultId}")
    public GoalDtos.KeyResultResponse updateKeyResult(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID keyResultId,
            @Valid @RequestBody GoalDtos.UpdateKeyResultRequest request) {
        return goalService.updateKeyResult(principal.getId(), workspaceId, keyResultId, request);
    }

    @GetMapping("/goals/{goalId}/milestones")
    public List<GoalDtos.MilestoneResponse> listMilestones(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId) {
        return goalService.listMilestones(principal.getId(), workspaceId, goalId);
    }

    @PostMapping("/goals/{goalId}/milestones")
    public GoalDtos.MilestoneResponse addMilestone(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId,
            @Valid @RequestBody GoalDtos.CreateMilestoneRequest request) {
        return goalService.addMilestone(principal.getId(), workspaceId, goalId, request);
    }

    @PutMapping("/milestones/{milestoneId}")
    public GoalDtos.MilestoneResponse updateMilestone(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID milestoneId,
            @Valid @RequestBody GoalDtos.UpdateMilestoneRequest request) {
        return goalService.updateMilestone(principal.getId(), workspaceId, milestoneId, request);
    }

    @GetMapping("/goals/{goalId}/tasks")
    public List<GoalDtos.GoalTaskLinkResponse> listLinkedTasks(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId) {
        return goalService.listLinks(principal.getId(), workspaceId, goalId);
    }

    @PostMapping("/goals/{goalId}/tasks")
    public GoalDtos.GoalTaskLinkResponse linkTask(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID goalId,
            @Valid @RequestBody GoalDtos.LinkTaskRequest request) {
        return goalService.linkTask(principal.getId(), workspaceId, goalId, request);
    }

    @GetMapping("/priorities")
    public List<GoalDtos.PriorityItem> priorities(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return prioritizationService.prioritize(principal.getId(), workspaceId);
    }
}
