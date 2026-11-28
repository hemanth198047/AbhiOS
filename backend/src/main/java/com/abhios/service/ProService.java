package com.abhios.service;

import com.abhios.api.dto.ProDtos;
import com.abhios.domain.pro.Achievement;
import com.abhios.domain.pro.AchievementRepository;
import com.abhios.domain.pro.Commitment;
import com.abhios.domain.pro.CommitmentRepository;
import com.abhios.domain.pro.CommitmentStatus;
import com.abhios.domain.pro.Decision;
import com.abhios.domain.pro.DecisionRepository;
import com.abhios.domain.pro.DecisionStatus;
import com.abhios.domain.pro.Risk;
import com.abhios.domain.pro.RiskImpact;
import com.abhios.domain.pro.RiskLikelihood;
import com.abhios.domain.pro.RiskRepository;
import com.abhios.domain.pro.RiskStatus;
import com.abhios.domain.pro.Stakeholder;
import com.abhios.domain.pro.StakeholderRepository;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final EnumSet<CommitmentStatus> OPEN_STATUSES =
            EnumSet.of(CommitmentStatus.OPEN, CommitmentStatus.IN_PROGRESS, CommitmentStatus.WAITING, CommitmentStatus.OVERDUE);

    private final StakeholderRepository stakeholderRepository;
    private final CommitmentRepository commitmentRepository;
    private final DecisionRepository decisionRepository;
    private final RiskRepository riskRepository;
    private final AchievementRepository achievementRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public ProService(
            StakeholderRepository stakeholderRepository,
            CommitmentRepository commitmentRepository,
            DecisionRepository decisionRepository,
            RiskRepository riskRepository,
            AchievementRepository achievementRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.stakeholderRepository = stakeholderRepository;
        this.commitmentRepository = commitmentRepository;
        this.decisionRepository = decisionRepository;
        this.riskRepository = riskRepository;
        this.achievementRepository = achievementRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public ProDtos.StakeholderResponse createStakeholder(
            UUID userId, UUID workspaceId, ProDtos.CreateStakeholderRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Stakeholder s = new Stakeholder(
                UUID.randomUUID(),
                workspaceId,
                request.name().trim(),
                request.roleTitle(),
                request.organization(),
                request.notes(),
                now);
        stakeholderRepository.save(s);
        return toStakeholder(s);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.StakeholderResponse> listStakeholders(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return stakeholderRepository.findByWorkspaceIdOrderByNameAsc(workspaceId).stream()
                .map(this::toStakeholder)
                .toList();
    }

    @Transactional
    public ProDtos.CommitmentResponse createCommitment(
            UUID userId, UUID workspaceId, ProDtos.CreateCommitmentRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (request.stakeholderId() != null) {
            requireStakeholder(workspaceId, request.stakeholderId());
        }
        Instant now = Instant.now();
        CommitmentStatus status = request.status() == null ? CommitmentStatus.OPEN : request.status();
        Commitment c = new Commitment(
                UUID.randomUUID(),
                workspaceId,
                request.promiseText().trim(),
                request.stakeholderId(),
                request.counterparty(),
                request.promisedAt() == null ? LocalDate.now(ZONE) : request.promisedAt(),
                request.dueAt(),
                request.followUpAt(),
                status,
                request.dependencies(),
                request.evidence(),
                request.linkedProjectId(),
                request.linkedTaskId(),
                now);
        commitmentRepository.save(c);
        return toCommitment(c);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.CommitmentResponse> listCommitments(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return commitmentRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(workspaceId).stream()
                .map(this::toCommitment)
                .toList();
    }

    @Transactional
    public ProDtos.CommitmentResponse updateCommitment(
            UUID userId, UUID workspaceId, UUID commitmentId, ProDtos.UpdateCommitmentRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Commitment c = commitmentRepository
                .findByIdAndWorkspaceId(commitmentId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Commitment not found"));
        if (request.stakeholderId() != null) {
            requireStakeholder(workspaceId, request.stakeholderId());
        }
        c.update(
                request.promiseText().trim(),
                request.stakeholderId(),
                request.counterparty(),
                request.promisedAt(),
                request.dueAt(),
                request.followUpAt(),
                request.status() == null ? c.getStatus() : request.status(),
                request.dependencies(),
                request.evidence(),
                request.outcome(),
                request.linkedProjectId(),
                request.linkedTaskId(),
                Instant.now());
        return toCommitment(c);
    }

    @Transactional
    public ProDtos.DecisionResponse createDecision(
            UUID userId, UUID workspaceId, ProDtos.CreateDecisionRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        DecisionStatus status = request.status() == null ? DecisionStatus.PROPOSED : request.status();
        Decision d = new Decision(
                UUID.randomUUID(),
                workspaceId,
                request.title().trim(),
                request.contextText(),
                request.problem(),
                request.objectives(),
                request.optionsText(),
                request.constraintsText(),
                request.tradeoffs(),
                request.rationale(),
                request.consequences(),
                request.risks(),
                status,
                request.decidedAt(),
                request.followUpAt(),
                request.linkedProjectId(),
                now);
        decisionRepository.save(d);
        return toDecision(d);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.DecisionResponse> listDecisions(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return decisionRepository.findByWorkspaceIdOrderByDecidedAtDescCreatedAtDesc(workspaceId).stream()
                .map(this::toDecision)
                .toList();
    }

    @Transactional
    public ProDtos.DecisionResponse updateDecision(
            UUID userId, UUID workspaceId, UUID decisionId, ProDtos.UpdateDecisionRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Decision d = decisionRepository
                .findByIdAndWorkspaceId(decisionId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Decision not found"));
        d.update(
                request.title().trim(),
                request.contextText(),
                request.problem(),
                request.objectives(),
                request.optionsText(),
                request.constraintsText(),
                request.tradeoffs(),
                request.rationale(),
                request.consequences(),
                request.risks(),
                request.status() == null ? d.getStatus() : request.status(),
                request.decidedAt(),
                request.followUpAt(),
                request.linkedProjectId(),
                Instant.now());
        return toDecision(d);
    }

    @Transactional
    public ProDtos.RiskResponse createRisk(UUID userId, UUID workspaceId, ProDtos.CreateRiskRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Risk risk = new Risk(
                UUID.randomUUID(),
                workspaceId,
                request.title().trim(),
                request.description(),
                request.category(),
                request.likelihood() == null ? RiskLikelihood.MEDIUM : request.likelihood(),
                request.impact() == null ? RiskImpact.MEDIUM : request.impact(),
                request.status() == null ? RiskStatus.OPEN : request.status(),
                request.mitigation(),
                request.ownerName(),
                request.reviewAt(),
                request.linkedProjectId(),
                request.linkedDecisionId(),
                now);
        riskRepository.save(risk);
        return toRisk(risk);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.RiskResponse> listRisks(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return riskRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId).stream()
                .map(this::toRisk)
                .toList();
    }

    @Transactional
    public ProDtos.AchievementResponse createAchievement(
            UUID userId, UUID workspaceId, ProDtos.CreateAchievementRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Achievement a = new Achievement(
                UUID.randomUUID(),
                workspaceId,
                userId,
                request.title().trim(),
                request.description(),
                request.evidence(),
                request.achievedOn() == null ? LocalDate.now(ZONE) : request.achievedOn(),
                request.category(),
                request.linkedProjectId(),
                request.linkedGoalId(),
                now);
        achievementRepository.save(a);
        return toAchievement(a);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.AchievementResponse> listAchievements(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return achievementRepository.findByWorkspaceIdAndUserIdOrderByAchievedOnDesc(workspaceId, userId).stream()
                .map(this::toAchievement)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProDtos.CommitmentResponse> overdueCommitments(UUID userId, Collection<UUID> workspaceIds) {
        List<UUID> allowed = workspaceAccessService.memberWorkspaceIds(userId);
        List<UUID> selected = workspaceIds == null || workspaceIds.isEmpty()
                ? allowed
                : workspaceIds.stream().filter(allowed::contains).toList();
        if (selected.isEmpty()) {
            return List.of();
        }
        return commitmentRepository
                .findByWorkspaceIdInAndDueAtBeforeAndStatusIn(selected, LocalDate.now(ZONE), OPEN_STATUSES)
                .stream()
                .map(this::toCommitment)
                .toList();
    }

    private Stakeholder requireStakeholder(UUID workspaceId, UUID stakeholderId) {
        return stakeholderRepository
                .findByIdAndWorkspaceId(stakeholderId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stakeholder not found"));
    }

    private ProDtos.StakeholderResponse toStakeholder(Stakeholder s) {
        return new ProDtos.StakeholderResponse(
                s.getId(), s.getWorkspaceId(), s.getName(), s.getRoleTitle(), s.getOrganization(), s.getNotes());
    }

    private ProDtos.CommitmentResponse toCommitment(Commitment c) {
        LocalDate today = LocalDate.now(ZONE);
        boolean overdue = c.getDueAt() != null
                && c.getDueAt().isBefore(today)
                && OPEN_STATUSES.contains(c.getStatus());
        CommitmentStatus display = overdue && c.getStatus() != CommitmentStatus.OVERDUE
                ? CommitmentStatus.OVERDUE
                : c.getStatus();
        return new ProDtos.CommitmentResponse(
                c.getId(),
                c.getWorkspaceId(),
                c.getPromiseText(),
                c.getStakeholderId(),
                c.getCounterparty(),
                c.getPromisedAt(),
                c.getDueAt(),
                c.getFollowUpAt(),
                display,
                overdue,
                c.getDependencies(),
                c.getEvidence(),
                c.getOutcome(),
                c.getLinkedProjectId(),
                c.getLinkedTaskId());
    }

    private ProDtos.DecisionResponse toDecision(Decision d) {
        return new ProDtos.DecisionResponse(
                d.getId(),
                d.getWorkspaceId(),
                d.getTitle(),
                d.getContextText(),
                d.getProblem(),
                d.getObjectives(),
                d.getOptionsText(),
                d.getConstraintsText(),
                d.getTradeoffs(),
                d.getRationale(),
                d.getConsequences(),
                d.getRisks(),
                d.getStatus(),
                d.getDecidedAt(),
                d.getFollowUpAt(),
                d.getLinkedProjectId());
    }

    private ProDtos.RiskResponse toRisk(Risk r) {
        return new ProDtos.RiskResponse(
                r.getId(),
                r.getWorkspaceId(),
                r.getTitle(),
                r.getDescription(),
                r.getCategory(),
                r.getLikelihood(),
                r.getImpact(),
                r.getStatus(),
                r.getMitigation(),
                r.getOwnerName(),
                r.getReviewAt(),
                r.getLinkedProjectId(),
                r.getLinkedDecisionId());
    }

    private ProDtos.AchievementResponse toAchievement(Achievement a) {
        return new ProDtos.AchievementResponse(
                a.getId(),
                a.getWorkspaceId(),
                a.getTitle(),
                a.getDescription(),
                a.getEvidence(),
                a.getAchievedOn(),
                a.getCategory(),
                a.getLinkedProjectId(),
                a.getLinkedGoalId());
    }
}
