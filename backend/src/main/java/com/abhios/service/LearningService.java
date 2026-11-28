package com.abhios.service;

import com.abhios.api.dto.LearningDtos;
import com.abhios.domain.learning.Flashcard;
import com.abhios.domain.learning.FlashcardRepository;
import com.abhios.domain.learning.LearningMilestone;
import com.abhios.domain.learning.LearningMilestoneRepository;
import com.abhios.domain.learning.LearningRoadmap;
import com.abhios.domain.learning.LearningRoadmapRepository;
import com.abhios.domain.learning.MilestoneStatus;
import com.abhios.domain.learning.RoadmapStatus;
import com.abhios.domain.learning.Skill;
import com.abhios.domain.learning.SkillRepository;
import com.abhios.domain.learning.SkillStatus;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LearningService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final SkillRepository skillRepository;
    private final LearningRoadmapRepository roadmapRepository;
    private final LearningMilestoneRepository milestoneRepository;
    private final FlashcardRepository flashcardRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public LearningService(
            SkillRepository skillRepository,
            LearningRoadmapRepository roadmapRepository,
            LearningMilestoneRepository milestoneRepository,
            FlashcardRepository flashcardRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.skillRepository = skillRepository;
        this.roadmapRepository = roadmapRepository;
        this.milestoneRepository = milestoneRepository;
        this.flashcardRepository = flashcardRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public LearningDtos.SkillResponse createSkill(UUID userId, UUID workspaceId, LearningDtos.CreateSkillRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Skill skill = new Skill(
                UUID.randomUUID(),
                workspaceId,
                request.name().trim(),
                request.category(),
                request.description(),
                request.currentLevel() == null ? 1 : request.currentLevel(),
                request.targetLevel() == null ? 5 : request.targetLevel(),
                request.status() == null ? SkillStatus.LEARNING : request.status(),
                now);
        skillRepository.save(skill);
        return toSkill(skill);
    }

    @Transactional(readOnly = true)
    public List<LearningDtos.SkillResponse> listSkills(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return skillRepository.findByWorkspaceIdOrderByNameAsc(workspaceId).stream()
                .map(this::toSkill)
                .toList();
    }

    @Transactional
    public LearningDtos.SkillResponse updateSkill(
            UUID userId, UUID workspaceId, UUID skillId, LearningDtos.UpdateSkillRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Skill skill = skillRepository
                .findByIdAndWorkspaceId(skillId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));
        skill.update(
                request.name().trim(),
                request.category(),
                request.description(),
                request.currentLevel() == null ? skill.getCurrentLevel() : request.currentLevel(),
                request.targetLevel() == null ? skill.getTargetLevel() : request.targetLevel(),
                request.status() == null ? skill.getStatus() : request.status(),
                Instant.now());
        return toSkill(skill);
    }

    @Transactional
    public LearningDtos.RoadmapResponse createRoadmap(
            UUID userId, UUID workspaceId, LearningDtos.CreateRoadmapRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (request.skillId() != null) {
            requireSkill(workspaceId, request.skillId());
        }
        Instant now = Instant.now();
        LearningRoadmap roadmap = new LearningRoadmap(
                UUID.randomUUID(),
                workspaceId,
                request.skillId(),
                request.title().trim(),
                request.objective(),
                request.status() == null ? RoadmapStatus.ACTIVE : request.status(),
                request.targetAt(),
                now);
        roadmapRepository.save(roadmap);
        return toRoadmap(roadmap);
    }

    @Transactional(readOnly = true)
    public List<LearningDtos.RoadmapResponse> listRoadmaps(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return roadmapRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId).stream()
                .map(this::toRoadmap)
                .toList();
    }

    @Transactional
    public LearningDtos.MilestoneResponse addMilestone(
            UUID userId, UUID workspaceId, UUID roadmapId, LearningDtos.CreateMilestoneRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireRoadmap(workspaceId, roadmapId);
        Instant now = Instant.now();
        int sort = (int) milestoneRepository.countByRoadmapIdAndWorkspaceId(roadmapId, workspaceId);
        LearningMilestone m = new LearningMilestone(
                UUID.randomUUID(),
                roadmapId,
                workspaceId,
                request.title().trim(),
                request.description(),
                MilestoneStatus.OPEN,
                request.dueAt(),
                sort,
                now);
        milestoneRepository.save(m);
        return toMilestone(m);
    }

    @Transactional
    public LearningDtos.MilestoneResponse completeMilestone(UUID userId, UUID workspaceId, UUID milestoneId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        LearningMilestone m = milestoneRepository
                .findByIdAndWorkspaceId(milestoneId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Milestone not found"));
        m.complete(Instant.now());
        return toMilestone(m);
    }

    @Transactional
    public LearningDtos.FlashcardResponse createFlashcard(
            UUID userId, UUID workspaceId, LearningDtos.CreateFlashcardRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        if (request.skillId() != null) {
            requireSkill(workspaceId, request.skillId());
        }
        Instant now = Instant.now();
        Flashcard card = new Flashcard(
                UUID.randomUUID(),
                workspaceId,
                request.skillId(),
                request.frontText().trim(),
                request.backText().trim(),
                LocalDate.now(ZONE),
                now);
        flashcardRepository.save(card);
        return toFlashcard(card);
    }

    @Transactional(readOnly = true)
    public List<LearningDtos.FlashcardResponse> dueFlashcards(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return flashcardRepository
                .findByWorkspaceIdAndDueOnLessThanEqualOrderByDueOnAsc(workspaceId, LocalDate.now(ZONE))
                .stream()
                .map(this::toFlashcard)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LearningDtos.FlashcardResponse> listFlashcards(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return flashcardRepository.findByWorkspaceIdOrderByDueOnAsc(workspaceId).stream()
                .map(this::toFlashcard)
                .toList();
    }

    @Transactional
    public LearningDtos.FlashcardResponse reviewFlashcard(
            UUID userId, UUID workspaceId, UUID cardId, LearningDtos.ReviewFlashcardRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Flashcard card = flashcardRepository
                .findByIdAndWorkspaceId(cardId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flashcard not found"));
        card.review(request.quality(), LocalDate.now(ZONE), Instant.now());
        return toFlashcard(card);
    }

    private Skill requireSkill(UUID workspaceId, UUID skillId) {
        return skillRepository
                .findByIdAndWorkspaceId(skillId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Skill not found"));
    }

    private LearningRoadmap requireRoadmap(UUID workspaceId, UUID roadmapId) {
        return roadmapRepository
                .findByIdAndWorkspaceId(roadmapId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Roadmap not found"));
    }

    private LearningDtos.SkillResponse toSkill(Skill s) {
        return new LearningDtos.SkillResponse(
                s.getId(),
                s.getWorkspaceId(),
                s.getName(),
                s.getCategory(),
                s.getDescription(),
                s.getCurrentLevel(),
                s.getTargetLevel(),
                s.getStatus());
    }

    private LearningDtos.RoadmapResponse toRoadmap(LearningRoadmap r) {
        List<LearningDtos.MilestoneResponse> milestones = milestoneRepository
                .findByRoadmapIdAndWorkspaceIdOrderBySortOrderAsc(r.getId(), r.getWorkspaceId())
                .stream()
                .map(this::toMilestone)
                .toList();
        return new LearningDtos.RoadmapResponse(
                r.getId(),
                r.getWorkspaceId(),
                r.getSkillId(),
                r.getTitle(),
                r.getObjective(),
                r.getStatus(),
                r.getTargetAt(),
                milestones);
    }

    private LearningDtos.MilestoneResponse toMilestone(LearningMilestone m) {
        return new LearningDtos.MilestoneResponse(
                m.getId(),
                m.getRoadmapId(),
                m.getTitle(),
                m.getDescription(),
                m.getStatus(),
                m.getDueAt(),
                m.getCompletedAt(),
                m.getSortOrder());
    }

    private LearningDtos.FlashcardResponse toFlashcard(Flashcard c) {
        return new LearningDtos.FlashcardResponse(
                c.getId(),
                c.getWorkspaceId(),
                c.getSkillId(),
                c.getFrontText(),
                c.getBackText(),
                c.getEaseFactor(),
                c.getIntervalDays(),
                c.getRepetitions(),
                c.getDueOn());
    }
}
