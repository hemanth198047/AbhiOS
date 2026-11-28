package com.abhios.api.dto;

import java.util.List;

public final class TodayDtos {
    private TodayDtos() {}

    public record TodayResponse(
            List<TaskDtos.TaskResponse> dueToday,
            List<TaskDtos.TaskResponse> overdue,
            List<GoalDtos.PriorityItem> topPriorities,
            List<GoalDtos.GoalAttentionItem> goalsNeedingAttention,
            long openInboxCount) {}
}
