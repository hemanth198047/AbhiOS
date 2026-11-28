package com.abhios.service;

import com.abhios.domain.task.TaskPriority;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Deterministic, zero-cost natural language heuristics for inbox capture.
 * Not an LLM — intentionally limited and explainable.
 */
@Component
public class InboxClassifier {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Kolkata");

    public record Suggestion(String type, String title, Instant dueAt, TaskPriority priority) {}

    public Suggestion classify(String rawText) {
        String text = rawText == null ? "" : rawText.trim();
        String lower = text.toLowerCase(Locale.ROOT);

        TaskPriority priority = TaskPriority.NONE;
        if (lower.contains("urgent") || lower.contains("asap") || lower.contains("p1")) {
            priority = TaskPriority.URGENT;
        } else if (lower.contains("important") || lower.contains("p2")) {
            priority = TaskPriority.HIGH;
        } else if (lower.contains("low priority") || lower.contains("p4")) {
            priority = TaskPriority.LOW;
        } else if (lower.contains("p3")) {
            priority = TaskPriority.MEDIUM;
        }

        Instant dueAt = null;
        ZonedDateTime now = ZonedDateTime.now(DEFAULT_ZONE);
        if (lower.contains("today")) {
            dueAt = now.toLocalDate().atTime(17, 0).atZone(DEFAULT_ZONE).toInstant();
        } else if (lower.contains("tomorrow")) {
            dueAt = now.toLocalDate().plusDays(1).atTime(17, 0).atZone(DEFAULT_ZONE).toInstant();
        } else if (lower.contains("next monday") || lower.contains("next week")) {
            LocalDate date = now.toLocalDate().with(DayOfWeek.MONDAY).plusWeeks(1);
            dueAt = date.atTime(10, 0).atZone(DEFAULT_ZONE).toInstant();
        } else {
            Matcher friday = Pattern.compile("\\bby friday\\b").matcher(lower);
            if (friday.find()) {
                LocalDate date = now.toLocalDate();
                while (date.getDayOfWeek() != DayOfWeek.FRIDAY) {
                    date = date.plusDays(1);
                }
                dueAt = date.atTime(17, 0).atZone(DEFAULT_ZONE).toInstant();
            }
        }

        String type = "TASK";
        if (lower.startsWith("remind me") || lower.startsWith("remember to")) {
            type = "REMINDER";
        } else if (lower.contains("goal") || lower.startsWith("i want to") || lower.contains("become a better")) {
            type = "GOAL";
        } else if (lower.contains("read ") || lower.contains("learn ") || lower.contains("study ")) {
            type = "LEARNING";
        }

        String title = text;
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }

        return new Suggestion(type, title, dueAt, priority);
    }
}
