package com.abhios.api.note;

import com.abhios.api.dto.NoteDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.NoteService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<NoteDtos.NoteResponse> list(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) String q) {
        return noteService.list(principal.getId(), workspaceId, q);
    }

    @PostMapping
    public NoteDtos.NoteResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody NoteDtos.CreateNoteRequest request) {
        return noteService.create(principal.getId(), workspaceId, request);
    }

    @PutMapping("/{noteId}")
    public NoteDtos.NoteResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID noteId,
            @Valid @RequestBody NoteDtos.UpdateNoteRequest request) {
        return noteService.update(principal.getId(), workspaceId, noteId, request);
    }

    @DeleteMapping("/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID noteId) {
        noteService.delete(principal.getId(), workspaceId, noteId);
    }

    @PostMapping("/{noteId}/links")
    public NoteDtos.NoteLinkResponse link(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID noteId,
            @Valid @RequestBody NoteDtos.CreateLinkRequest request) {
        return noteService.link(principal.getId(), workspaceId, noteId, request);
    }
}
