package com.abhios.service;

import com.abhios.api.dto.GrowthDtos;
import com.abhios.domain.growth.BehavioralReflection;
import com.abhios.domain.growth.BehavioralReflectionRepository;
import com.abhios.domain.growth.PersonalValue;
import com.abhios.domain.growth.PersonalValueRepository;
import com.abhios.domain.growth.WheelAssessment;
import com.abhios.domain.growth.WheelAssessmentRepository;
import com.abhios.domain.growth.WheelScore;
import com.abhios.domain.growth.WheelScoreRepository;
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
public class GrowthService {

    public static final List<String> DEFAULT_WHEEL_DOMAINS = List.of(
            "Career",
            "Finance",
            "Health",
            "Family",
            "Friends",
            "Growth",
            "Recreation",
            "Environment");

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final PersonalValueRepository valueRepository;
    private final BehavioralReflectionRepository reflectionRepository;
    private final WheelAssessmentRepository wheelAssessmentRepository;
    private final WheelScoreRepository wheelScoreRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public GrowthService(
            PersonalValueRepository valueRepository,
            BehavioralReflectionRepository reflectionRepository,
            WheelAssessmentRepository wheelAssessmentRepository,
            WheelScoreRepository wheelScoreRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.valueRepository = valueRepository;
        this.reflectionRepository = reflectionRepository;
        this.wheelAssessmentRepository = wheelAssessmentRepository;
        this.wheelScoreRepository = wheelScoreRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public GrowthDtos.ValueResponse createValue(UUID userId, UUID workspaceId, GrowthDtos.CreateValueRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        int rank = request.rankOrder() == null
                ? (int) valueRepository.countByWorkspaceId(workspaceId) + 1
                : request.rankOrder();
        PersonalValue value = new PersonalValue(
                UUID.randomUUID(), workspaceId, request.name().trim(), request.description(), rank, now);
        valueRepository.save(value);
        return toValue(value);
    }

    @Transactional(readOnly = true)
    public List<GrowthDtos.ValueResponse> listValues(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return valueRepository.findByWorkspaceIdOrderByRankOrderAscNameAsc(workspaceId).stream()
                .map(this::toValue)
                .toList();
    }

    @Transactional
    public GrowthDtos.ValueResponse updateValue(
            UUID userId, UUID workspaceId, UUID valueId, GrowthDtos.UpdateValueRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        PersonalValue value = valueRepository
                .findByIdAndWorkspaceId(valueId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Value not found"));
        value.update(
                request.name().trim(),
                request.description(),
                request.rankOrder() == null ? value.getRankOrder() : request.rankOrder(),
                Instant.now());
        return toValue(value);
    }

    @Transactional
    public GrowthDtos.ReflectionResponse createReflection(
            UUID userId, UUID workspaceId, GrowthDtos.CreateReflectionRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        boolean exclude = request.excludeFromAi() == null || request.excludeFromAi();
        BehavioralReflection reflection = new BehavioralReflection(
                UUID.randomUUID(),
                workspaceId,
                userId,
                request.situation().trim(),
                request.triggerText(),
                request.emotion(),
                request.behavior(),
                request.consequence(),
                request.alternativeResponse(),
                request.lesson(),
                request.futureIntention(),
                exclude,
                now);
        reflectionRepository.save(reflection);
        return toReflection(reflection);
    }

    @Transactional(readOnly = true)
    public List<GrowthDtos.ReflectionResponse> listReflections(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return reflectionRepository.findByWorkspaceIdAndUserIdOrderByCreatedAtDesc(workspaceId, userId).stream()
                .map(this::toReflection)
                .toList();
    }

    @Transactional
    public GrowthDtos.WheelAssessmentResponse createWheel(
            UUID userId, UUID workspaceId, GrowthDtos.CreateWheelRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        LocalDate day = request.assessedOn() == null ? LocalDate.now(ZONE) : request.assessedOn();
        WheelAssessment assessment =
                new WheelAssessment(UUID.randomUUID(), workspaceId, userId, day, request.notes(), now);
        wheelAssessmentRepository.save(assessment);
        List<WheelScore> scores = request.scores().stream()
                .map(s -> new WheelScore(
                        UUID.randomUUID(),
                        assessment.getId(),
                        workspaceId,
                        s.domainName().trim(),
                        s.score()))
                .toList();
        wheelScoreRepository.saveAll(scores);
        return toWheel(assessment, scores);
    }

    @Transactional(readOnly = true)
    public List<GrowthDtos.WheelAssessmentResponse> listWheels(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return wheelAssessmentRepository.findByWorkspaceIdAndUserIdOrderByAssessedOnDesc(workspaceId, userId).stream()
                .map(a -> toWheel(
                        a,
                        wheelScoreRepository.findByAssessmentIdAndWorkspaceIdOrderByDomainNameAsc(
                                a.getId(), workspaceId)))
                .toList();
    }

    @Transactional(readOnly = true)
    public GrowthDtos.WheelAssessmentResponse getWheel(UUID userId, UUID workspaceId, UUID assessmentId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        WheelAssessment assessment = wheelAssessmentRepository
                .findByIdAndWorkspaceIdAndUserId(assessmentId, workspaceId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Wheel assessment not found"));
        return toWheel(
                assessment,
                wheelScoreRepository.findByAssessmentIdAndWorkspaceIdOrderByDomainNameAsc(assessmentId, workspaceId));
    }

    @Transactional(readOnly = true)
    public List<String> wheelDomains(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return DEFAULT_WHEEL_DOMAINS;
    }

    private GrowthDtos.ValueResponse toValue(PersonalValue v) {
        return new GrowthDtos.ValueResponse(v.getId(), v.getWorkspaceId(), v.getName(), v.getDescription(), v.getRankOrder());
    }

    private GrowthDtos.ReflectionResponse toReflection(BehavioralReflection r) {
        return new GrowthDtos.ReflectionResponse(
                r.getId(),
                r.getWorkspaceId(),
                r.getSituation(),
                r.getTriggerText(),
                r.getEmotion(),
                r.getBehavior(),
                r.getConsequence(),
                r.getAlternativeResponse(),
                r.getLesson(),
                r.getFutureIntention(),
                r.isExcludeFromAi(),
                r.getCreatedAt());
    }

    private GrowthDtos.WheelAssessmentResponse toWheel(WheelAssessment a, List<WheelScore> scores) {
        List<GrowthDtos.WheelScoreResponse> scoreResponses = scores.stream()
                .map(s -> new GrowthDtos.WheelScoreResponse(s.getId(), s.getDomainName(), s.getScore()))
                .toList();
        double avg = scores.isEmpty()
                ? 0
                : scores.stream().mapToInt(WheelScore::getScore).average().orElse(0);
        return new GrowthDtos.WheelAssessmentResponse(
                a.getId(),
                a.getWorkspaceId(),
                a.getAssessedOn(),
                a.getNotes(),
                a.getCreatedAt(),
                scoreResponses,
                Math.round(avg * 10.0) / 10.0);
    }
}
