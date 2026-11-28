package com.abhios.service;

import com.abhios.api.dto.ProDtos;
import com.abhios.domain.pro.Commitment;
import com.abhios.domain.pro.CommitmentRepository;
import com.abhios.domain.pro.CommitmentStatus;
import com.abhios.domain.pro.Meeting;
import com.abhios.domain.pro.MeetingAction;
import com.abhios.domain.pro.MeetingActionRepository;
import com.abhios.domain.pro.MeetingActionStatus;
import com.abhios.domain.pro.MeetingParticipant;
import com.abhios.domain.pro.MeetingParticipantRepository;
import com.abhios.domain.pro.MeetingRepository;
import com.abhios.domain.pro.MeetingStatus;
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
public class MeetingService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final MeetingRepository meetingRepository;
    private final MeetingParticipantRepository participantRepository;
    private final MeetingActionRepository actionRepository;
    private final CommitmentRepository commitmentRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public MeetingService(
            MeetingRepository meetingRepository,
            MeetingParticipantRepository participantRepository,
            MeetingActionRepository actionRepository,
            CommitmentRepository commitmentRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.meetingRepository = meetingRepository;
        this.participantRepository = participantRepository;
        this.actionRepository = actionRepository;
        this.commitmentRepository = commitmentRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public ProDtos.MeetingResponse create(UUID userId, UUID workspaceId, ProDtos.CreateMeetingRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Meeting meeting = new Meeting(
                UUID.randomUUID(),
                workspaceId,
                request.title().trim(),
                request.objectives(),
                request.agenda(),
                request.notes(),
                request.locationOrLink(),
                request.startsAt(),
                request.endsAt(),
                request.status() == null ? MeetingStatus.PLANNED : request.status(),
                request.linkedCalendarEventId(),
                request.linkedProjectId(),
                now);
        meetingRepository.save(meeting);
        if (request.participants() != null) {
            for (ProDtos.ParticipantInput p : request.participants()) {
                participantRepository.save(new MeetingParticipant(
                        UUID.randomUUID(),
                        meeting.getId(),
                        workspaceId,
                        p.stakeholderId(),
                        p.displayName().trim(),
                        p.roleInMeeting()));
            }
        }
        return toResponse(meeting);
    }

    @Transactional(readOnly = true)
    public List<ProDtos.MeetingResponse> list(UUID userId, UUID workspaceId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        return meetingRepository.findByWorkspaceIdOrderByStartsAtDescCreatedAtDesc(workspaceId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProDtos.MeetingResponse update(
            UUID userId, UUID workspaceId, UUID meetingId, ProDtos.UpdateMeetingRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Meeting meeting = requireMeeting(workspaceId, meetingId);
        meeting.update(
                request.title().trim(),
                request.objectives(),
                request.agenda(),
                request.notes(),
                request.locationOrLink(),
                request.startsAt(),
                request.endsAt(),
                request.status() == null ? meeting.getStatus() : request.status(),
                request.linkedCalendarEventId(),
                request.linkedProjectId(),
                Instant.now());
        return toResponse(meeting);
    }

    @Transactional
    public ProDtos.MeetingActionResponse addAction(
            UUID userId, UUID workspaceId, UUID meetingId, ProDtos.CreateMeetingActionRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireMeeting(workspaceId, meetingId);
        Instant now = Instant.now();
        MeetingAction action = new MeetingAction(
                UUID.randomUUID(),
                meetingId,
                workspaceId,
                request.description().trim(),
                request.ownerName(),
                request.dueAt(),
                MeetingActionStatus.OPEN,
                now);
        if (Boolean.TRUE.equals(request.promoteToCommitment())) {
            Commitment commitment = new Commitment(
                    UUID.randomUUID(),
                    workspaceId,
                    request.description().trim(),
                    null,
                    request.ownerName(),
                    LocalDate.now(ZONE),
                    request.dueAt(),
                    null,
                    CommitmentStatus.OPEN,
                    null,
                    "From meeting " + meetingId,
                    null,
                    null,
                    now);
            commitmentRepository.save(commitment);
            action.linkCommitment(commitment.getId());
        }
        actionRepository.save(action);
        return toAction(action);
    }

    private Meeting requireMeeting(UUID workspaceId, UUID meetingId) {
        return meetingRepository
                .findByIdAndWorkspaceId(meetingId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Meeting not found"));
    }

    private ProDtos.MeetingResponse toResponse(Meeting m) {
        List<ProDtos.ParticipantResponse> participants = participantRepository
                .findByMeetingIdAndWorkspaceIdOrderByDisplayNameAsc(m.getId(), m.getWorkspaceId())
                .stream()
                .map(p -> new ProDtos.ParticipantResponse(
                        p.getId(), p.getStakeholderId(), p.getDisplayName(), p.getRoleInMeeting()))
                .toList();
        List<ProDtos.MeetingActionResponse> actions = actionRepository
                .findByMeetingIdAndWorkspaceIdOrderByCreatedAtAsc(m.getId(), m.getWorkspaceId())
                .stream()
                .map(this::toAction)
                .toList();
        return new ProDtos.MeetingResponse(
                m.getId(),
                m.getWorkspaceId(),
                m.getTitle(),
                m.getObjectives(),
                m.getAgenda(),
                m.getNotes(),
                m.getLocationOrLink(),
                m.getStartsAt(),
                m.getEndsAt(),
                m.getStatus(),
                m.getLinkedCalendarEventId(),
                m.getLinkedProjectId(),
                participants,
                actions);
    }

    private ProDtos.MeetingActionResponse toAction(MeetingAction a) {
        return new ProDtos.MeetingActionResponse(
                a.getId(),
                a.getMeetingId(),
                a.getDescription(),
                a.getOwnerName(),
                a.getDueAt(),
                a.getStatus(),
                a.getLinkedCommitmentId(),
                a.getLinkedTaskId());
    }
}
