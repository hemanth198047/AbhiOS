package com.abhios.service;

import com.abhios.api.dto.GoalDtos;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalMeasurementType;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.goal.GoalStatus;
import com.abhios.domain.goal.GoalTaskLink;
import com.abhios.domain.goal.GoalTaskLinkRepository;
import com.abhios.domain.goal.KeyResult;
import com.abhios.domain.goal.KeyResultRepository;
import com.abhios.domain.goal.KeyResultStatus;
import com.abhios.domain.goal.Milestone;
import com.abhios.domain.goal.MilestoneRepository;
import com.abhios.domain.goal.MilestoneStatus;
import com.abhios.domain.lifedomain.LifeDomainRepository;
import com.abhios.domain.task.TaskRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final KeyResultRepository keyResultRepository;
    private final MilestoneRepository milestoneRepository;
    private final GoalTaskLinkRepository goalTaskLinkRepository;
    private final LifeDomainRepository lifeDomainRepository;
    private final TaskRepository taskRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public GoalService(
            GoalRepository goalRepository,
            KeyResultRepository keyResultRepository,
            MilestoneRepository milestoneRepository,
            GoalTaskLinkRepository goalTaskLinkRepository,
            LifeDomainRepository lifeDomainRepository,
            TaskRepository taskRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.goalRepository = goalRepository;
        this.keyResultRepository = keyResultRepository;
        this.milestoneRepository = milestoneRepository;
        this.goalTaskLinkRepository = goalTaskLinkRepository;
        this.lifeDomainRepository = lifeDomainRepository;
        this.taskRepository = taskRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public GoalDtos.GoalResponse create(UUID userId, UUID workspaceId, GoalDtos.CreateGoalRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        validateLifeDomain(workspaceId, request.lifeDomainId());
        Instant now = Instant.now();
        Goal goal = new Goal(
                UUID.randomUUID(),
                workspaceId,
                request.lifeDomainId(),
                request.title().trim(),
                request.statement(),
                request.motivation(),
                request.category(),
                request.measurementType() == null ? GoalMeasurementType.QUALITATIVE : request.measurementType(),
                request.baselineValue(),
                request.targetValue(),
                request.currentValue(),
                request.unit(),
                request.startAt(),
                request.targetAt(),
                now);
        goalRepository.save(goal);
        return toResponse(goal);
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.GoalResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return goalRepository.findByWorkspaceIdOrderByUpdatedAtDesc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GoalDtos.GoalResponse get(UUID userId, UUID workspaceId, UUID goalId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return toResponse(requireGoal(workspaceId, goalId));
    }

    @Transactional
    public GoalDtos.GoalResponse update(
            UUID userId, UUID workspaceId, UUID goalId, GoalDtos.UpdateGoalRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Goal goal = requireGoal(workspaceId, goalId);
        validateLifeDomain(workspaceId, request.lifeDomainId());
        goal.update(
                request.lifeDomainId(),
                request.title().trim(),
                request.statement(),
                request.motivation(),
                request.category(),
                request.status() == null ? goal.getStatus() : request.status(),
                request.measurementType() == null ? goal.getMeasurementType() : request.measurementType(),
                request.baselineValue(),
                request.targetValue(),
                request.currentValue(),
                request.unit(),
                request.startAt(),
                request.targetAt(),
                Instant.now());
        return toResponse(goal);
    }

    @Transactional
    public GoalDtos.KeyResultResponse addKeyResult(
            UUID userId, UUID workspaceId, UUID goalId, GoalDtos.CreateKeyResultRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        Instant now = Instant.now();
        KeyResult kr = new KeyResult(
                UUID.randomUUID(),
                workspaceId,
                goalId,
                request.title().trim(),
                request.targetValue(),
                request.currentValue(),
                request.unit(),
                now);
        keyResultRepository.save(kr);
        return toKr(kr);
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.KeyResultResponse> listKeyResults(UUID userId, UUID workspaceId, UUID goalId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        return keyResultRepository.findByGoalIdAndWorkspaceIdOrderByCreatedAtAsc(goalId, workspaceId).stream()
                .map(this::toKr)
                .toList();
    }

    @Transactional
    public GoalDtos.KeyResultResponse updateKeyResult(
            UUID userId, UUID workspaceId, UUID krId, GoalDtos.UpdateKeyResultRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        KeyResult kr = keyResultRepository
                .findByIdAndWorkspaceId(krId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Key result not found"));
        kr.update(
                request.title().trim(),
                request.targetValue(),
                request.currentValue(),
                request.unit(),
                request.status() == null ? KeyResultStatus.OPEN : request.status(),
                Instant.now());
        return toKr(kr);
    }

    @Transactional
    public GoalDtos.MilestoneResponse addMilestone(
            UUID userId, UUID workspaceId, UUID goalId, GoalDtos.CreateMilestoneRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        Instant now = Instant.now();
        Milestone ms = new Milestone(UUID.randomUUID(), workspaceId, goalId, request.title().trim(), request.dueAt(), now);
        milestoneRepository.save(ms);
        return toMs(ms);
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.MilestoneResponse> listMilestones(UUID userId, UUID workspaceId, UUID goalId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        return milestoneRepository.findByGoalIdAndWorkspaceIdOrderByDueAtAscCreatedAtAsc(goalId, workspaceId).stream()
                .map(this::toMs)
                .toList();
    }

    @Transactional
    public GoalDtos.MilestoneResponse updateMilestone(
            UUID userId, UUID workspaceId, UUID milestoneId, GoalDtos.UpdateMilestoneRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Milestone ms = milestoneRepository
                .findByIdAndWorkspaceId(milestoneId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Milestone not found"));
        ms.update(
                request.title().trim(),
                request.dueAt(),
                request.status() == null ? MilestoneStatus.PENDING : request.status(),
                Instant.now());
        return toMs(ms);
    }

    @Transactional
    public GoalDtos.GoalTaskLinkResponse linkTask(
            UUID userId, UUID workspaceId, UUID goalId, GoalDtos.LinkTaskRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        if (request.taskId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "taskId required");
        }
        taskRepository
                .findByIdAndWorkspaceId(request.taskId(), workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Task not in workspace"));
        if (goalTaskLinkRepository.existsByGoalIdAndTaskIdAndWorkspaceId(goalId, request.taskId(), workspaceId)) {
            GoalTaskLink existing = goalTaskLinkRepository
                    .findByGoalIdAndTaskIdAndWorkspaceId(goalId, request.taskId(), workspaceId)
                    .orElseThrow();
            return new GoalDtos.GoalTaskLinkResponse(
                    existing.getId(), existing.getGoalId(), existing.getTaskId(), existing.getCreatedAt());
        }
        GoalTaskLink link =
                new GoalTaskLink(UUID.randomUUID(), workspaceId, goalId, request.taskId(), Instant.now());
        goalTaskLinkRepository.save(link);
        return new GoalDtos.GoalTaskLinkResponse(link.getId(), link.getGoalId(), link.getTaskId(), link.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<GoalDtos.GoalTaskLinkResponse> listLinks(UUID userId, UUID workspaceId, UUID goalId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireGoal(workspaceId, goalId);
        return goalTaskLinkRepository.findByGoalIdAndWorkspaceId(goalId, workspaceId).stream()
                .map(l -> new GoalDtos.GoalTaskLinkResponse(l.getId(), l.getGoalId(), l.getTaskId(), l.getCreatedAt()))
                .toList();
    }

    public GoalDtos.GoalResponse toResponse(Goal goal) {
        long links = goalTaskLinkRepository.countByGoalIdAndWorkspaceId(goal.getId(), goal.getWorkspaceId());
        return new GoalDtos.GoalResponse(
                goal.getId(),
                goal.getWorkspaceId(),
                goal.getLifeDomainId(),
                goal.getTitle(),
                goal.getStatement(),
                goal.getMotivation(),
                goal.getCategory(),
                goal.getStatus(),
                goal.getMeasurementType(),
                goal.getBaselineValue(),
                goal.getTargetValue(),
                goal.getCurrentValue(),
                goal.getUnit(),
                goal.getStartAt(),
                goal.getTargetAt(),
                links,
                goal.getUpdatedAt());
    }

    private Goal requireGoal(UUID workspaceId, UUID goalId) {
        return goalRepository
                .findByIdAndWorkspaceId(goalId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Goal not found"));
    }

    private void validateLifeDomain(UUID workspaceId, UUID lifeDomainId) {
        if (lifeDomainId == null) {
            return;
        }
        lifeDomainRepository
                .findByIdAndWorkspaceId(lifeDomainId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Life domain not in workspace"));
    }

    private GoalDtos.KeyResultResponse toKr(KeyResult kr) {
        return new GoalDtos.KeyResultResponse(
                kr.getId(),
                kr.getWorkspaceId(),
                kr.getGoalId(),
                kr.getTitle(),
                kr.getTargetValue(),
                kr.getCurrentValue(),
                kr.getUnit(),
                kr.getStatus());
    }

    private GoalDtos.MilestoneResponse toMs(Milestone ms) {
        return new GoalDtos.MilestoneResponse(
                ms.getId(),
                ms.getWorkspaceId(),
                ms.getGoalId(),
                ms.getTitle(),
                ms.getDueAt(),
                ms.getCompletedAt(),
                ms.getStatus());
    }
}
