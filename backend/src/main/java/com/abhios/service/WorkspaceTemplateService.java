package com.abhios.service;

import com.abhios.api.dto.GrowthDtos;
import com.abhios.api.dto.ProDtos;
import com.abhios.domain.lifedomain.LifeDomain;
import com.abhios.domain.lifedomain.LifeDomainRepository;
import com.abhios.domain.pro.RiskImpact;
import com.abhios.domain.pro.RiskLikelihood;
import com.abhios.domain.pro.RiskStatus;
import com.abhios.domain.workspace.Workspace;
import com.abhios.domain.workspace.WorkspaceRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceTemplateService {

    public static final String PRINCIPAL_ARCHITECT = "principal-architect";
    public static final String GENERAL_PROFESSIONAL = "general-professional";

    private final WorkspaceAccessService workspaceAccessService;
    private final WorkspaceRepository workspaceRepository;
    private final LifeDomainRepository lifeDomainRepository;
    private final GrowthService growthService;
    private final ProService proService;

    public WorkspaceTemplateService(
            WorkspaceAccessService workspaceAccessService,
            WorkspaceRepository workspaceRepository,
            LifeDomainRepository lifeDomainRepository,
            GrowthService growthService,
            ProService proService) {
        this.workspaceAccessService = workspaceAccessService;
        this.workspaceRepository = workspaceRepository;
        this.lifeDomainRepository = lifeDomainRepository;
        this.growthService = growthService;
        this.proService = proService;
    }

    @Transactional(readOnly = true)
    public List<Map<String, String>> listTemplates() {
        return List.of(
                Map.of(
                        "key",
                        PRINCIPAL_ARCHITECT,
                        "name",
                        "Principal Architect",
                        "description",
                        "ADRs, technical risks, architecture priorities, stakeholder commitments"),
                Map.of(
                        "key",
                        GENERAL_PROFESSIONAL,
                        "name",
                        "General professional",
                        "description",
                        "Commitments, decisions, stakeholders, and career growth domains"));
    }

    @Transactional
    public Map<String, Object> apply(UUID userId, UUID workspaceId, String templateKey) {
        Workspace workspace = workspaceAccessService.requireMembership(workspaceId, userId);
        String key = templateKey == null ? PRINCIPAL_ARCHITECT : templateKey.trim().toLowerCase();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("templateKey", key);
        result.put("workspaceId", workspaceId);

        if (PRINCIPAL_ARCHITECT.equals(key)) {
            seedArchitectDomains(workspaceId);
            seedIfNoValues(userId, workspaceId, List.of(
                    Map.entry("Technical excellence", "Prefer clear trade-offs over cleverness"),
                    Map.entry("Reliability", "Protect user trust and uptime"),
                    Map.entry("Clarity", "Write decisions others can re-run")));
            if (proService.listRisks(userId, workspaceId).isEmpty()) {
                proService.createRisk(
                        userId,
                        workspaceId,
                        new ProDtos.CreateRiskRequest(
                                "Undocumented critical path",
                                "Architecture decisions without ADRs create tribal knowledge risk",
                                "Architecture",
                                RiskLikelihood.MEDIUM,
                                RiskImpact.HIGH,
                                RiskStatus.OPEN,
                                "Require ADR for irreversible platform choices",
                                "Principal Architect",
                                null,
                                null,
                                null));
                proService.createRisk(
                        userId,
                        workspaceId,
                        new ProDtos.CreateRiskRequest(
                                "Single-region dependency",
                                "Production availability tied to one region",
                                "Reliability",
                                RiskLikelihood.LOW,
                                RiskImpact.CRITICAL,
                                RiskStatus.OPEN,
                                "Plan multi-region failover for core services",
                                "Principal Architect",
                                null,
                                null,
                                null));
            }
            if (workspace.getDescription() == null || workspace.getDescription().isBlank()) {
                workspace.updateDescription(
                        "Principal Architect cockpit — roadmaps, ADRs, risks, stakeholders, commitments");
                workspaceRepository.save(workspace);
            }
            result.put("seeded", List.of("lifeDomains", "values", "starterRisks"));
        } else if (GENERAL_PROFESSIONAL.equals(key)) {
            seedArchitectDomains(workspaceId);
            seedIfNoValues(userId, workspaceId, List.of(
                    Map.entry("Follow-through", "Close loops on commitments"),
                    Map.entry("Stakeholder trust", "Communicate early and clearly")));
            result.put("seeded", List.of("lifeDomains", "values"));
        } else {
            result.put("seeded", List.of());
            result.put("error", "Unknown template key");
        }

        result.put("values", growthService.listValues(userId, workspaceId));
        result.put("risks", proService.listRisks(userId, workspaceId));
        return result;
    }

    private void seedArchitectDomains(UUID workspaceId) {
        if (lifeDomainRepository.countByWorkspaceId(workspaceId) > 0) {
            return;
        }
        Instant now = Instant.now();
        String[] domains = {
            "Architecture delivery",
            "Technical leadership",
            "Stakeholder management",
            "Reliability & security",
            "Learning & mentoring",
            "Career growth"
        };
        int i = 0;
        for (String name : domains) {
            lifeDomainRepository.save(new LifeDomain(UUID.randomUUID(), workspaceId, name, null, 5, i++, now));
        }
    }

    private void seedIfNoValues(UUID userId, UUID workspaceId, List<Map.Entry<String, String>> values) {
        if (!growthService.listValues(userId, workspaceId).isEmpty()) {
            return;
        }
        int rank = 1;
        for (Map.Entry<String, String> entry : values) {
            growthService.createValue(
                    userId,
                    workspaceId,
                    new GrowthDtos.CreateValueRequest(entry.getKey(), entry.getValue(), rank++));
        }
    }
}
