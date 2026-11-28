package com.abhios.api.dto;

import java.util.List;

public final class TodayDtos {
    private TodayDtos() {}

    public record TodayResponse(
            List<TaskDtos.TaskResponse> dueToday,
            List<TaskDtos.TaskResponse> overdue,
            List<GoalDtos.PriorityItem> topPriorities,
            List<GoalDtos.GoalAttentionItem> goalsNeedingAttention,
            List<CalendarDtos.EventResponse> todaysEvents,
            CalendarDtos.CapacitySnapshot capacity,
            long openInboxCount,
            List<ProDtos.CommitmentResponse> overdueCommitments) {}
}
