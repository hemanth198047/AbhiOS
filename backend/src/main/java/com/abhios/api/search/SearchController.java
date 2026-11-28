package com.abhios.api.search;

import com.abhios.api.dto.TaskDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.TaskService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final TaskService taskService;

    public SearchController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDtos.TaskResponse> search(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID workspaceId,
            @RequestParam String q) {
        return taskService.search(principal.getId(), workspaceId, q);
    }
}
