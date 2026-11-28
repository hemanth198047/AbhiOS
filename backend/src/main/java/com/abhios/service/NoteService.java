package com.abhios.service;

import com.abhios.api.dto.NoteDtos;
import com.abhios.domain.note.Note;
import com.abhios.domain.note.NoteLink;
import com.abhios.domain.note.NoteLinkRepository;
import com.abhios.domain.note.NoteRepository;
import com.abhios.domain.note.NoteType;
import com.abhios.exception.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final NoteLinkRepository noteLinkRepository;
    private final WorkspaceAccessService workspaceAccessService;

    public NoteService(
            NoteRepository noteRepository,
            NoteLinkRepository noteLinkRepository,
            WorkspaceAccessService workspaceAccessService) {
        this.noteRepository = noteRepository;
        this.noteLinkRepository = noteLinkRepository;
        this.workspaceAccessService = workspaceAccessService;
    }

    @Transactional
    public NoteDtos.NoteResponse create(UUID userId, UUID workspaceId, NoteDtos.CreateNoteRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Instant now = Instant.now();
        Note note = new Note(
                UUID.randomUUID(),
                workspaceId,
                userId,
                request.title().trim(),
                request.body().trim(),
                request.noteType() == null ? NoteType.FLEETING : request.noteType(),
                request.tags(),
                Boolean.TRUE.equals(request.pinned()),
                Boolean.TRUE.equals(request.excludeFromAi()),
                now);
        noteRepository.save(note);
        return toResponse(note);
    }

    @Transactional(readOnly = true)
    public List<NoteDtos.NoteResponse> list(UUID userId, UUID workspaceId, String q) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        List<Note> notes = q == null || q.isBlank()
                ? noteRepository.findByWorkspaceIdOrderByPinnedDescUpdatedAtDesc(workspaceId)
                : noteRepository.search(workspaceId, q.trim());
        return notes.stream().map(this::toResponse).toList();
    }

    @Transactional
    public NoteDtos.NoteResponse update(
            UUID userId, UUID workspaceId, UUID noteId, NoteDtos.UpdateNoteRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Note note = requireNote(workspaceId, noteId);
        note.update(
                request.title().trim(),
                request.body().trim(),
                request.noteType() == null ? note.getNoteType() : request.noteType(),
                request.tags(),
                request.pinned() == null ? note.isPinned() : request.pinned(),
                request.excludeFromAi() == null ? note.isExcludeFromAi() : request.excludeFromAi(),
                Instant.now());
        return toResponse(note);
    }

    @Transactional
    public void delete(UUID userId, UUID workspaceId, UUID noteId) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        Note note = requireNote(workspaceId, noteId);
        noteLinkRepository.findByWorkspaceIdAndSourceNoteId(workspaceId, noteId).forEach(noteLinkRepository::delete);
        noteLinkRepository.findByWorkspaceIdAndTargetNoteId(workspaceId, noteId).forEach(noteLinkRepository::delete);
        noteRepository.delete(note);
    }

    @Transactional
    public NoteDtos.NoteLinkResponse link(
            UUID userId, UUID workspaceId, UUID sourceNoteId, NoteDtos.CreateLinkRequest request) {
        workspaceAccessService.requireMembership(workspaceId, userId);
        requireNote(workspaceId, sourceNoteId);
        requireNote(workspaceId, request.targetNoteId());
        if (sourceNoteId.equals(request.targetNoteId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot link a note to itself");
        }
        NoteLink existing = noteLinkRepository
                .findByWorkspaceIdAndSourceNoteIdAndTargetNoteId(workspaceId, sourceNoteId, request.targetNoteId())
                .orElse(null);
        if (existing != null) {
            return new NoteDtos.NoteLinkResponse(
                    existing.getId(), existing.getSourceNoteId(), existing.getTargetNoteId(), existing.getLinkLabel());
        }
        NoteLink link = new NoteLink(
                UUID.randomUUID(),
                workspaceId,
                sourceNoteId,
                request.targetNoteId(),
                request.linkLabel(),
                Instant.now());
        noteLinkRepository.save(link);
        return new NoteDtos.NoteLinkResponse(
                link.getId(), link.getSourceNoteId(), link.getTargetNoteId(), link.getLinkLabel());
    }

    private Note requireNote(UUID workspaceId, UUID noteId) {
        return noteRepository
                .findByIdAndWorkspaceId(noteId, workspaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    private NoteDtos.NoteResponse toResponse(Note n) {
        List<NoteDtos.NoteLinkResponse> links = noteLinkRepository
                .findByWorkspaceIdAndSourceNoteId(n.getWorkspaceId(), n.getId())
                .stream()
                .map(l -> new NoteDtos.NoteLinkResponse(
                        l.getId(), l.getSourceNoteId(), l.getTargetNoteId(), l.getLinkLabel()))
                .toList();
        return new NoteDtos.NoteResponse(
                n.getId(),
                n.getWorkspaceId(),
                n.getTitle(),
                n.getBody(),
                n.getNoteType(),
                n.getTags(),
                n.isPinned(),
                n.isExcludeFromAi(),
                n.getCreatedAt(),
                n.getUpdatedAt(),
                links);
    }
}
