package com.abhios.api.dto;

import com.abhios.domain.learning.MilestoneStatus;
import com.abhios.domain.learning.RoadmapStatus;
import com.abhios.domain.learning.SkillStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class LearningDtos {
    private LearningDtos() {}

    public record CreateSkillRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 120) String category,
            @Size(max = 2000) String description,
            @Min(0) @Max(10) Integer currentLevel,
            @Min(0) @Max(10) Integer targetLevel,
            SkillStatus status) {}

    public record UpdateSkillRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 120) String category,
            @Size(max = 2000) String description,
            @Min(0) @Max(10) Integer currentLevel,
            @Min(0) @Max(10) Integer targetLevel,
            SkillStatus status) {}

    public record SkillResponse(
            UUID id,
            UUID workspaceId,
            String name,
            String category,
            String description,
            int currentLevel,
            int targetLevel,
            SkillStatus status) {}

    public record CreateRoadmapRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 4000) String objective,
            UUID skillId,
            RoadmapStatus status,
            LocalDate targetAt) {}

    public record CreateMilestoneRequest(
            @NotBlank @Size(max = 300) String title,
            @Size(max = 2000) String description,
            LocalDate dueAt) {}

    public record MilestoneResponse(
            UUID id,
            UUID roadmapId,
            String title,
            String description,
            MilestoneStatus status,
            LocalDate dueAt,
            Instant completedAt,
            int sortOrder) {}

    public record RoadmapResponse(
            UUID id,
            UUID workspaceId,
            UUID skillId,
            String title,
            String objective,
            RoadmapStatus status,
            LocalDate targetAt,
            List<MilestoneResponse> milestones) {}

    public record CreateFlashcardRequest(
            @NotBlank @Size(max = 2000) String frontText,
            @NotBlank @Size(max = 4000) String backText,
            UUID skillId) {}

    public record ReviewFlashcardRequest(@Min(0) @Max(5) int quality) {}

    public record FlashcardResponse(
            UUID id,
            UUID workspaceId,
            UUID skillId,
            String frontText,
            String backText,
            double easeFactor,
            int intervalDays,
            int repetitions,
            LocalDate dueOn) {}
}
