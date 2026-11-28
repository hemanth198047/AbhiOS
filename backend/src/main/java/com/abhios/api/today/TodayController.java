package com.abhios.api.today;

import com.abhios.api.dto.TodayDtos;
import com.abhios.security.UserPrincipal;
import com.abhios.service.TodayService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/today")
public class TodayController {

    private final TodayService todayService;

    public TodayController(TodayService todayService) {
        this.todayService = todayService;
    }

    @GetMapping
    public TodayDtos.TodayResponse today(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) List<UUID> workspaceIds) {
        return todayService.today(principal.getId(), workspaceIds);
    }
}
