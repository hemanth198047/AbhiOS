package com.abhios.ai;

import com.abhios.api.dto.ProDtos;
import com.abhios.service.LearningService;
import com.abhios.service.ProService;
import com.abhios.service.TodayService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Default "AI" path: deterministic, local, no network, no paid APIs.
 * Surfaces overdue commitments, due flashcards, and capacity pressure.
 */
@Component
public class DeterministicInsightProvider implements AiProvider {

    private final ProService proService;
    private final LearningService learningService;
    private final TodayService todayService;

    public DeterministicInsightProvider(
            ProService proService, LearningService learningService, TodayService todayService) {
        this.proService = proService;
        this.learningService = learningService;
        this.todayService = todayService;
    }

    @Override
    public String id() {
        return "deterministic-local";
    }

    @Override
    public String displayName() {
        return "Deterministic local";
    }

    @Override
    public boolean paid() {
        return false;
    }

    @Override
    public boolean available() {
        return true;
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public List<AiInsight> insights(UUID userId, UUID workspaceId, InsightRequest request) {
        List<AiInsight> insights = new ArrayList<>();
        List<ProDtos.CommitmentResponse> overdue = proService.overdueCommitments(userId, List.of(workspaceId));
        if (!overdue.isEmpty()) {
            insights.add(new AiInsight(
                    "commitments",
                    overdue.size() + " overdue commitment" + (overdue.size() == 1 ? "" : "s"),
                    "Start with: " + overdue.getFirst().promiseText(),
                    0.95));
        }
        int dueCards = learningService.dueFlashcards(userId, workspaceId).size();
        if (dueCards > 0) {
            insights.add(new AiInsight(
                    "learning",
                    dueCards + " flashcard" + (dueCards == 1 ? "" : "s") + " due",
                    "A short review session protects spaced repetition gains.",
                    0.9));
        }
        var today = todayService.today(userId, List.of(workspaceId));
        if (today.capacity() != null && today.capacity().overcommitted()) {
            insights.add(new AiInsight(
                    "capacity",
                    "Day looks overcommitted",
                    today.capacity().explanation(),
                    0.85));
        }
        if (insights.isEmpty()) {
            insights.add(new AiInsight(
                    "status",
                    "No urgent signals",
                    "Commitments and learning load look calm in this workspace.",
                    0.7));
        }
        return insights;
    }

    @Override
    public String assist(UUID userId, UUID workspaceId, String kind, String input, String modelId) {
        String text = input == null ? "" : input.trim();
        return switch (kind == null ? "" : kind.toUpperCase()) {
            case "SUGGEST_NEXT" -> text.isBlank()
                    ? "Pick one overdue commitment or a due flashcard — small closed loops beat open loops."
                    : "Next step for \"" + truncate(text, 80) + "\": define a 25-minute outcome and schedule it.";
            case "SUMMARIZE" -> text.isBlank()
                    ? "Nothing to summarize yet."
                    : "Summary: " + truncate(text, 220);
            default -> "Deterministic assist: keep workspaces isolated, confirm high-impact actions, prefer local free models.";
        };
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
