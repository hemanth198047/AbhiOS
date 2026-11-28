package com.abhios.service;

import com.abhios.api.dto.CommercialDtos;
import com.abhios.domain.commercial.OnboardingProgress;
import com.abhios.domain.commercial.OnboardingProgressRepository;
import com.abhios.domain.task.TaskRepository;
import com.abhios.domain.workspace.WorkspaceMemberRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OnboardingService {

    private final OnboardingProgressRepository progressRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OnboardingService(
            OnboardingProgressRepository progressRepository,
            WorkspaceMemberRepository workspaceMemberRepository,
            TaskRepository taskRepository) {
        this.progressRepository = progressRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public CommercialDtos.OnboardingResponse status(UUID userId) {
        boolean hasWorkspace = !workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).isEmpty();
        boolean hasTask = workspaceMemberRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .anyMatch(m -> !taskRepository.findByWorkspaceIdOrderByDueAtAscCreatedAtDesc(m.getWorkspaceId()).isEmpty());

        List<CommercialDtos.OnboardingStep> steps = new ArrayList<>();
        steps.add(new CommercialDtos.OnboardingStep("account", "Create your account", true));
        steps.add(new CommercialDtos.OnboardingStep("workspace", "Open your Personal workspace", hasWorkspace));
        steps.add(new CommercialDtos.OnboardingStep("task", "Capture your first task", hasTask));
        steps.add(new CommercialDtos.OnboardingStep("today", "Visit Today and review capacity", hasTask));
        steps.add(new CommercialDtos.OnboardingStep("settings", "Review AI + integrations in Settings", false));

        OnboardingProgress saved = progressRepository.findById(userId).orElse(null);
        if (saved != null && saved.isCompleted()) {
            return new CommercialDtos.OnboardingResponse(true, steps);
        }

        boolean completed = steps.stream().filter(s -> !"settings".equals(s.key())).allMatch(CommercialDtos.OnboardingStep::done);
        Map<String, Boolean> map = new LinkedHashMap<>();
        for (CommercialDtos.OnboardingStep s : steps) {
            map.put(s.key(), s.done());
        }
        try {
            String json = objectMapper.writeValueAsString(map);
            if (saved == null) {
                progressRepository.save(new OnboardingProgress(userId, json, completed, Instant.now()));
            } else {
                saved.update(json, completed, Instant.now());
                progressRepository.save(saved);
            }
        } catch (Exception ignored) {
            /* best-effort persistence */
        }
        return new CommercialDtos.OnboardingResponse(completed, steps);
    }

    @Transactional
    public CommercialDtos.OnboardingResponse dismiss(UUID userId) {
        CommercialDtos.OnboardingResponse current = status(userId);
        progressRepository
                .findById(userId)
                .ifPresentOrElse(
                        p -> {
                            p.update(p.getChecklistJson(), true, Instant.now());
                            progressRepository.save(p);
                        },
                        () -> progressRepository.save(
                                new OnboardingProgress(userId, "{}", true, Instant.now())));
        return new CommercialDtos.OnboardingResponse(true, current.steps());
    }
}
