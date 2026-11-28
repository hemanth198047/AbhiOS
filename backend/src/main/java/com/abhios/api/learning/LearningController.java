package com.abhios.api.learning;

import com.abhios.api.dto.LearningDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.LearningService;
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
public class LearningController {

    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/skills")
    public List<LearningDtos.SkillResponse> listSkills(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return learningService.listSkills(principal.getId(), workspaceId);
    }

    @PostMapping("/skills")
    public LearningDtos.SkillResponse createSkill(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody LearningDtos.CreateSkillRequest request) {
        return learningService.createSkill(principal.getId(), workspaceId, request);
    }

    @PutMapping("/skills/{skillId}")
    public LearningDtos.SkillResponse updateSkill(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID skillId,
            @Valid @RequestBody LearningDtos.UpdateSkillRequest request) {
        return learningService.updateSkill(principal.getId(), workspaceId, skillId, request);
    }

    @GetMapping("/learning-roadmaps")
    public List<LearningDtos.RoadmapResponse> listRoadmaps(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return learningService.listRoadmaps(principal.getId(), workspaceId);
    }

    @PostMapping("/learning-roadmaps")
    public LearningDtos.RoadmapResponse createRoadmap(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody LearningDtos.CreateRoadmapRequest request) {
        return learningService.createRoadmap(principal.getId(), workspaceId, request);
    }

    @PostMapping("/learning-roadmaps/{roadmapId}/milestones")
    public LearningDtos.MilestoneResponse addMilestone(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID roadmapId,
            @Valid @RequestBody LearningDtos.CreateMilestoneRequest request) {
        return learningService.addMilestone(principal.getId(), workspaceId, roadmapId, request);
    }

    @PostMapping("/learning-milestones/{milestoneId}/complete")
    public LearningDtos.MilestoneResponse completeMilestone(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID milestoneId) {
        return learningService.completeMilestone(principal.getId(), workspaceId, milestoneId);
    }

    @GetMapping("/flashcards")
    public List<LearningDtos.FlashcardResponse> listFlashcards(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return learningService.listFlashcards(principal.getId(), workspaceId);
    }

    @GetMapping("/flashcards/due")
    public List<LearningDtos.FlashcardResponse> dueFlashcards(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return learningService.dueFlashcards(principal.getId(), workspaceId);
    }

    @PostMapping("/flashcards")
    public LearningDtos.FlashcardResponse createFlashcard(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody LearningDtos.CreateFlashcardRequest request) {
        return learningService.createFlashcard(principal.getId(), workspaceId, request);
    }

    @PostMapping("/flashcards/{cardId}/review")
    public LearningDtos.FlashcardResponse reviewFlashcard(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID cardId,
            @Valid @RequestBody LearningDtos.ReviewFlashcardRequest request) {
        return learningService.reviewFlashcard(principal.getId(), workspaceId, cardId, request);
    }
}
