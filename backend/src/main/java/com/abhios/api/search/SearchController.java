package com.abhios.api.search;

import com.abhios.api.dto.SearchDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.SearchService;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public SearchDtos.SearchResponse search(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID workspaceId,
            @RequestParam String q) {
        return searchService.search(principal.getId(), workspaceId, q);
    }
}
