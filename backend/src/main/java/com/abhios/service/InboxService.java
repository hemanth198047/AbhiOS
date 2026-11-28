package com.abhios.service;

import com.abhios.api.dto.CalendarDtos;
import com.abhios.api.dto.GoalDtos;
import com.abhios.api.dto.InboxDtos;
import com.abhios.api.dto.NoteDtos;
import com.abhios.api.dto.TaskDtos;
import com.abhios.domain.calendar.CalendarEventType;
import com.abhios.domain.inbox.InboxItem;
import com.abhios.domain.inbox.InboxItemRepository;
import com.abhios.domain.inbox.InboxStatus;
import com.abhios.domain.note.NoteType;
import com.abhios.domain.task.TaskPriority;
import com.abhios.exception.ApiException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InboxService {

    private final InboxItemRepository inboxItemRepository;
    private final InboxClassifier inboxClassifier;
    private final WorkspaceAccessService workspaceAccessService;
    private final TaskService taskService;
    private final GoalService goalService;
    private final NoteService noteService;
    private final CalendarService calendarService;

    public InboxService(
            InboxItemRepository inboxItemRepository,
            InboxClassifier inboxClassifier,
            WorkspaceAccessService workspaceAccessService,
            TaskService taskService,
            GoalService goalService,
            NoteService noteService,
            CalendarService calendarService) {
        this.inboxItemRepository = inboxItemRepository;
        this.inboxClassifier = inboxClassifier;
        this.workspaceAccessService = workspaceAccessService;
        this.taskService = taskService;
        this.goalService = goalService;
        this.noteService = noteService;
        this.calendarService = calendarService;
    }

    @Transactional
    public InboxDtos.InboxItemResponse capture(UUID userId, InboxDtos.CaptureRequest request) {
        UUID workspaceId = request.workspaceId();
        if (workspaceId != null) {
            workspaceAccessService.requireMembership(workspaceId, userId);
        }
        InboxClassifier.Suggestion suggestion = inboxClassifier.classify(request.text());
        Instant now = Instant.now();
        InboxItem item = new InboxItem(
                UUID.randomUUID(),
                userId,
                workspaceId,
                request.text().trim(),
                suggestion.type(),
                suggestion.title(),
                suggestion.dueAt(),
                suggestion.priority(),
                now);
        inboxItemRepository.save(item);
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public List<InboxDtos.InboxItemResponse> listOpen(UUID userId) {
        return inboxItemRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, InboxStatus.OPEN).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InboxDtos.InboxItemResponse process(UUID userId, UUID itemId, InboxDtos.ProcessRequest request) {
        InboxItem item = inboxItemRepository
                .findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inbox item not found"));
        if (item.getStatus() != InboxStatus.OPEN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Inbox item already processed");
        }

        String action = request.action() == null ? "" : request.action().trim().toUpperCase();
        Instant now = Instant.now();
        if ("TRASH".equals(action)) {
            item.trash(now);
            return toResponse(item);
        }

        UUID workspaceId = request.workspaceId() != null ? request.workspaceId() : item.getWorkspaceId();
        if (workspaceId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "workspaceId required to process this item");
        }
        workspaceAccessService.requireMembership(workspaceId, userId);

        String title = request.title() != null && !request.title().isBlank()
                ? request.title().trim()
                : (item.getSuggestedTitle() != null ? item.getSuggestedTitle() : item.getRawText());
        TaskPriority priority = request.priority() != null
                ? request.priority()
                : (item.getSuggestedPriority() != null ? item.getSuggestedPriority() : TaskPriority.NONE);
        Instant dueAt = request.dueAt() != null ? request.dueAt() : item.getSuggestedDueAt();

        return switch (action) {
            case "CREATE_TASK" -> {
                TaskDtos.TaskResponse task = taskService.create(
                        userId,
                        workspaceId,
                        new TaskDtos.CreateTaskRequest(
                                title, item.getRawText(), priority, dueAt, null, null, null));
                item.markProcessed("TASK", task.id(), now);
                yield toResponse(item);
            }
            case "CREATE_GOAL" -> {
                GoalDtos.GoalResponse goal = goalService.create(
                        userId,
                        workspaceId,
                        new GoalDtos.CreateGoalRequest(
                                title,
                                item.getRawText(),
                                null,
                                "PERSONAL",
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null));
                item.markProcessed("GOAL", goal.id(), now);
                yield toResponse(item);
            }
            case "CREATE_NOTE" -> {
                NoteDtos.NoteResponse note = noteService.create(
                        userId,
                        workspaceId,
                        new NoteDtos.CreateNoteRequest(
                                title.length() > 300 ? title.substring(0, 300) : title,
                                item.getRawText(),
                                NoteType.FLEETING,
                                null,
                                false,
                                false));
                item.markProcessed("NOTE", note.id(), now);
                yield toResponse(item);
            }
            case "CREATE_REMINDER" -> {
                Instant start = dueAt != null ? dueAt : now.plus(Duration.ofHours(1));
                Instant end = start.plus(Duration.ofMinutes(30));
                CalendarDtos.EventResponse event = calendarService.create(
                        userId,
                        workspaceId,
                        new CalendarDtos.CreateEventRequest(
                                title,
                                item.getRawText(),
                                start,
                                end,
                                false,
                                CalendarEventType.PERSONAL,
                                null,
                                null));
                item.markProcessed("REMINDER", event.id(), now);
                yield toResponse(item);
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported action");
        };
    }

    private InboxDtos.InboxItemResponse toResponse(InboxItem item) {
        return new InboxDtos.InboxItemResponse(
                item.getId(),
                item.getWorkspaceId(),
                item.getRawText(),
                item.getSuggestedType(),
                item.getSuggestedTitle(),
                item.getSuggestedDueAt(),
                item.getSuggestedPriority(),
                item.getStatus(),
                item.getProcessedEntityType(),
                item.getProcessedEntityId(),
                item.getCreatedAt());
    }
}
