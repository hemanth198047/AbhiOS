package com.abhios.service;

import com.abhios.api.dto.NoteDtos;
import com.abhios.api.dto.ProDtos;
import com.abhios.api.dto.SearchDtos;
import com.abhios.api.dto.TaskDtos;
import com.abhios.domain.calendar.CalendarEvent;
import com.abhios.domain.calendar.CalendarEventRepository;
import com.abhios.domain.goal.Goal;
import com.abhios.domain.goal.GoalRepository;
import com.abhios.domain.habit.Habit;
import com.abhios.domain.habit.HabitRepository;
import com.abhios.domain.journal.JournalEntry;
import com.abhios.domain.journal.JournalEntryRepository;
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
    private final GoalRepository goalRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final HabitRepository habitRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public SearchService(
            TaskService taskService,
            NoteService noteService,
            ProService proService,
            GoalRepository goalRepository,
            CalendarEventRepository calendarEventRepository,
            HabitRepository habitRepository,
            JournalEntryRepository journalEntryRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.taskService = taskService;
        this.noteService = noteService;
        this.proService = proService;
        this.goalRepository = goalRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.habitRepository = habitRepository;
        this.journalEntryRepository = journalEntryRepository;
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
                        .filter(c -> matchesCommitment(c, query))
                        .toList();

        List<SearchDtos.SearchHit> hits = new ArrayList<>();
        tasks.forEach(t -> hits.add(new SearchDtos.SearchHit(
                "task", t.id(), t.title(), t.notes() == null ? "" : truncate(t.notes()))));
        notes.forEach(n -> hits.add(new SearchDtos.SearchHit("note", n.id(), n.title(), truncate(n.body()))));
        commitments.forEach(c -> hits.add(new SearchDtos.SearchHit(
                "commitment", c.id(), c.promiseText(), c.counterparty() == null ? "" : c.counterparty())));

        if (!query.isBlank()) {
            String needle = query.toLowerCase(Locale.ROOT);
            for (Goal g : goalRepository.findByWorkspaceIdOrderByUpdatedAtDesc(workspaceId)) {
                if (contains(g.getTitle(), needle)
                        || contains(g.getStatement(), needle)
                        || contains(g.getMotivation(), needle)) {
                    hits.add(new SearchDtos.SearchHit(
                            "goal", g.getId(), g.getTitle(), truncate(g.getStatement())));
                }
            }
            for (CalendarEvent e : calendarEventRepository.findByWorkspaceIdOrderByStartsAtAsc(workspaceId)) {
                if (contains(e.getTitle(), needle) || contains(e.getNotes(), needle)) {
                    hits.add(new SearchDtos.SearchHit(
                            "calendar", e.getId(), e.getTitle(), truncate(e.getNotes())));
                }
            }
            for (Habit h : habitRepository.findByWorkspaceIdOrderByTitleAsc(workspaceId)) {
                if (contains(h.getTitle(), needle) || contains(h.getMotivation(), needle)) {
                    hits.add(new SearchDtos.SearchHit(
                            "habit", h.getId(), h.getTitle(), truncate(h.getMotivation())));
                }
            }
            for (JournalEntry j :
                    journalEntryRepository.findByWorkspaceIdAndUserIdOrderByCreatedAtDesc(workspaceId, userId)) {
                if (contains(j.getTitle(), needle) || contains(j.getBody(), needle)) {
                    String title = j.getTitle() != null && !j.getTitle().isBlank()
                            ? j.getTitle()
                            : j.getEntryType().name();
                    hits.add(new SearchDtos.SearchHit("journal", j.getId(), title, truncate(j.getBody())));
                }
            }
        }

        return new SearchDtos.SearchResponse(tasks, notes, commitments, hits);
    }

    private boolean matchesCommitment(ProDtos.CommitmentResponse c, String q) {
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
