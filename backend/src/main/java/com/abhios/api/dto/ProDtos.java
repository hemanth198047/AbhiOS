package com.abhios.api.dto;

import com.abhios.domain.pro.CommitmentStatus;
import com.abhios.domain.pro.DecisionStatus;
import com.abhios.domain.pro.MeetingActionStatus;
import com.abhios.domain.pro.MeetingStatus;
import com.abhios.domain.pro.RiskImpact;
import com.abhios.domain.pro.RiskLikelihood;
import com.abhios.domain.pro.RiskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProDtos {
    private ProDtos() {}

    public record CreateStakeholderRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 200) String roleTitle,
            @Size(max = 200) String organization,
            @Size(max = 2000) String notes) {}

    public record StakeholderResponse(
            UUID id, UUID workspaceId, String name, String roleTitle, String organization, String notes) {}

    public record CreateCommitmentRequest(
            @NotBlank @Size(max = 2000) String promiseText,
            UUID stakeholderId,
            @Size(max = 200) String counterparty,
            LocalDate promisedAt,
            LocalDate dueAt,
            LocalDate followUpAt,
            CommitmentStatus status,
            @Size(max = 2000) String dependencies,
            @Size(max = 4000) String evidence,
            UUID linkedProjectId,
            UUID linkedTaskId) {}

    public record UpdateCommitmentRequest(
            @NotBlank @Size(max = 2000) String promiseText,
            UUID stakeholderId,
            @Size(max = 200) String counterparty,
            LocalDate promisedAt,
            LocalDate dueAt,
            LocalDate followUpAt,
            CommitmentStatus status,
            @Size(max = 2000) String dependencies,
            @Size(max = 4000) String evidence,
            @Size(max = 2000) String outcome,
            UUID linkedProjectId,
            UUID linkedTaskId) {}

    public record CommitmentResponse(
            UUID id,
            UUID workspaceId,
            String promiseText,
            UUID stakeholderId,
            String counterparty,
            LocalDate promisedAt,
            LocalDate dueAt,
            LocalDate followUpAt,
            CommitmentStatus status,
            boolean overdue,
            String dependencies,
            String evidence,
            String outcome,
            UUID linkedProjectId,
            UUID linkedTaskId) {}

    public record CreateDecisionRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String contextText,
            @Size(max = 4000) String problem,
            @Size(max = 4000) String objectives,
            @Size(max = 4000) String optionsText,
            @Size(max = 4000) String constraintsText,
            @Size(max = 4000) String tradeoffs,
            @Size(max = 4000) String rationale,
            @Size(max = 4000) String consequences,
            @Size(max = 4000) String risks,
            DecisionStatus status,
            LocalDate decidedAt,
            LocalDate followUpAt,
            UUID linkedProjectId) {}

    public record UpdateDecisionRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String contextText,
            @Size(max = 4000) String problem,
            @Size(max = 4000) String objectives,
            @Size(max = 4000) String optionsText,
            @Size(max = 4000) String constraintsText,
            @Size(max = 4000) String tradeoffs,
            @Size(max = 4000) String rationale,
            @Size(max = 4000) String consequences,
            @Size(max = 4000) String risks,
            DecisionStatus status,
            LocalDate decidedAt,
            LocalDate followUpAt,
            UUID linkedProjectId) {}

    public record DecisionResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String contextText,
            String problem,
            String objectives,
            String optionsText,
            String constraintsText,
            String tradeoffs,
            String rationale,
            String consequences,
            String risks,
            DecisionStatus status,
            LocalDate decidedAt,
            LocalDate followUpAt,
            UUID linkedProjectId) {}

    public record CreateRiskRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String description,
            @Size(max = 64) String category,
            RiskLikelihood likelihood,
            RiskImpact impact,
            RiskStatus status,
            @Size(max = 4000) String mitigation,
            @Size(max = 200) String ownerName,
            LocalDate reviewAt,
            UUID linkedProjectId,
            UUID linkedDecisionId) {}

    public record RiskResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String description,
            String category,
            RiskLikelihood likelihood,
            RiskImpact impact,
            RiskStatus status,
            String mitigation,
            String ownerName,
            LocalDate reviewAt,
            UUID linkedProjectId,
            UUID linkedDecisionId) {}

    public record CreateAchievementRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String description,
            @Size(max = 4000) String evidence,
            LocalDate achievedOn,
            @Size(max = 64) String category,
            UUID linkedProjectId,
            UUID linkedGoalId) {}

    public record AchievementResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String description,
            String evidence,
            LocalDate achievedOn,
            String category,
            UUID linkedProjectId,
            UUID linkedGoalId) {}

    public record ParticipantInput(
            UUID stakeholderId, @NotBlank @Size(max = 200) String displayName, @Size(max = 120) String roleInMeeting) {}

    public record CreateMeetingRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String objectives,
            @Size(max = 8000) String agenda,
            @Size(max = 8000) String notes,
            @Size(max = 500) String locationOrLink,
            Instant startsAt,
            Instant endsAt,
            MeetingStatus status,
            UUID linkedCalendarEventId,
            UUID linkedProjectId,
            List<ParticipantInput> participants) {}

    public record UpdateMeetingRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String objectives,
            @Size(max = 8000) String agenda,
            @Size(max = 8000) String notes,
            @Size(max = 500) String locationOrLink,
            Instant startsAt,
            Instant endsAt,
            MeetingStatus status,
            UUID linkedCalendarEventId,
            UUID linkedProjectId) {}

    public record ParticipantResponse(
            UUID id, UUID stakeholderId, String displayName, String roleInMeeting) {}

    public record MeetingActionResponse(
            UUID id,
            UUID meetingId,
            String description,
            String ownerName,
            LocalDate dueAt,
            MeetingActionStatus status,
            UUID linkedCommitmentId,
            UUID linkedTaskId) {}

    public record MeetingResponse(
            UUID id,
            UUID workspaceId,
            String title,
            String objectives,
            String agenda,
            String notes,
            String locationOrLink,
            Instant startsAt,
            Instant endsAt,
            MeetingStatus status,
            UUID linkedCalendarEventId,
            UUID linkedProjectId,
            List<ParticipantResponse> participants,
            List<MeetingActionResponse> actions) {}

    public record CreateMeetingActionRequest(
            @NotBlank @Size(max = 2000) String description,
            @Size(max = 200) String ownerName,
            LocalDate dueAt,
            Boolean promoteToCommitment) {}
}
