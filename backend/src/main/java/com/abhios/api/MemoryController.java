package com.abhios.api;

import com.abhios.api.dto.MemoryDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.AiMemoryService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/ai/memory")
public class MemoryController {

    private final AiMemoryService aiMemoryService;

    public MemoryController(AiMemoryService aiMemoryService) {
        this.aiMemoryService = aiMemoryService;
    }

    @GetMapping
    public List<MemoryDtos.MemoryResponse> list(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID workspaceId) {
        return aiMemoryService.list(principal.getId(), workspaceId);
    }

    @PostMapping
    public MemoryDtos.MemoryResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @Valid @RequestBody MemoryDtos.CreateMemoryRequest body) {
        return aiMemoryService.create(principal.getId(), workspaceId, body);
    }

    @PutMapping("/{memoryId}")
    public MemoryDtos.MemoryResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID memoryId,
            @Valid @RequestBody MemoryDtos.UpdateMemoryRequest body) {
        return aiMemoryService.update(principal.getId(), workspaceId, memoryId, body);
    }

    @DeleteMapping("/{memoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID workspaceId,
            @PathVariable UUID memoryId) {
        aiMemoryService.delete(principal.getId(), workspaceId, memoryId);
    }
}
