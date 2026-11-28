package com.abhios.api.review;

import com.abhios.security.UserPrincipal;
import com.abhios.service.ReviewService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/daily")
    public Map<String, Object> daily(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) List<UUID> workspaceIds) {
        return reviewService.daily(principal.getId(), workspaceIds);
    }

    @GetMapping("/weekly")
    public Map<String, Object> weekly(
            @AuthenticationPrincipal UserPrincipal principal, @RequestParam UUID workspaceId) {
        return reviewService.weekly(principal.getId(), workspaceId);
    }

    public record SaveReviewRequest(
            @NotBlank String type,
            UUID workspaceId,
            @NotBlank @Size(max = 8000) String answers) {}

    @PostMapping("/save")
    public Map<String, Object> save(
            @AuthenticationPrincipal UserPrincipal principal, @RequestBody SaveReviewRequest request) {
        return reviewService.save(principal.getId(), request.type(), request.workspaceId(), request.answers());
    }
}
