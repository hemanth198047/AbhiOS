package com.abhios.api.dto;

import java.util.List;
import java.util.UUID;

public final class SearchDtos {
    private SearchDtos() {}

    public record SearchHit(String type, UUID id, String title, String snippet) {}

    public record SearchResponse(
            List<TaskDtos.TaskResponse> tasks,
            List<NoteDtos.NoteResponse> notes,
            List<ProDtos.CommitmentResponse> commitments,
            List<SearchHit> hits) {}
}
