package com.abhios.service;

import com.abhios.api.dto.NoteDtos;
import com.abhios.api.dto.ProDtos;
import com.abhios.api.dto.SearchDtos;
import com.abhios.api.dto.TaskDtos;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchService {

    private final TaskService taskService;
    private final NoteService noteService;
    private final ProService proService;
    private final WorkspaceAccessService workspaceAccessService;

    public SearchService(
            TaskService taskService,
            NoteService noteService,
            ProService proService,
            WorkspaceAccessService workspaceAccessService) {
        this.taskService = taskService;
        this.noteService = noteService;
        this.proService = proService;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional(readOnly = true)
    public SearchDtos.SearchResponse search(UUID userId, UUID workspaceId, String q) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        String query = q == null ? "" : q.trim();
        List<TaskDtos.TaskResponse> tasks =
                query.isBlank() ? List.of() : taskService.search(userId, workspaceId, query);
        List<NoteDtos.NoteResponse> notes =
                query.isBlank() ? List.of() : noteService.list(userId, workspaceId, query);
        List<ProDtos.CommitmentResponse> commitments = query.isBlank()
                ? List.of()
                : proService.listCommitments(userId, workspaceId).stream()
                        .filter(c -> matches(c, query))
                        .toList();

        List<SearchDtos.SearchHit> hits = new ArrayList<>();
        tasks.forEach(t -> hits.add(new SearchDtos.SearchHit(
                "task", t.id(), t.title(), t.notes() == null ? "" : truncate(t.notes()))));
        notes.forEach(n -> hits.add(new SearchDtos.SearchHit("note", n.id(), n.title(), truncate(n.body()))));
        commitments.forEach(c -> hits.add(new SearchDtos.SearchHit(
                "commitment", c.id(), c.promiseText(), c.counterparty() == null ? "" : c.counterparty())));
        return new SearchDtos.SearchResponse(tasks, notes, commitments, hits);
    }

    private boolean matches(ProDtos.CommitmentResponse c, String q) {
        String needle = q.toLowerCase(Locale.ROOT);
        return contains(c.promiseText(), needle)
                || contains(c.counterparty(), needle)
                || contains(c.outcome(), needle)
                || contains(c.evidence(), needle);
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String truncate(String value) {
        if (value == null) return "";
        return value.length() <= 160 ? value : value.substring(0, 160) + "…";
    }
}
