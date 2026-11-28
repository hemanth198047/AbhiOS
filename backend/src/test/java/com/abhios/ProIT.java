package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ProIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void commitmentsAndDecisionsStayIsolatedWithOverdueDetection() throws Exception {
        String tokenA = register("pro-a-" + UUID.randomUUID() + "@example.com", "Pro A");
        String tokenB = register("pro-b-" + UUID.randomUUID() + "@example.com", "Pro B");
        String wsA = createWorkspace(tokenA, "A Pro");
        String wsB = createWorkspace(tokenB, "B Pro");

        MvcResult stakeholderResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/stakeholders")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "VP Engineering",
                                "roleTitle", "Sponsor",
                                "organization", "Wissen"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("VP Engineering"))
                .andReturn();
        String stakeholderId =
                objectMapper.readTree(stakeholderResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/stakeholders").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        Map<String, Object> commitment = new HashMap<>();
        commitment.put("promiseText", "Deliver architecture review notes");
        commitment.put("stakeholderId", stakeholderId);
        commitment.put("counterparty", "VP Engineering");
        commitment.put("dueAt", LocalDate.now().minusDays(1).toString());
        commitment.put("status", "OPEN");

        MvcResult commitmentResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/commitments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commitment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdue").value(true))
                .andExpect(jsonPath("$.status").value("OVERDUE"))
                .andReturn();
        String commitmentId =
                objectMapper.readTree(commitmentResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/commitments").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/workspaces/" + wsA + "/commitments/" + commitmentId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "promiseText", "Deliver architecture review notes",
                                "stakeholderId", stakeholderId,
                                "status", "DONE",
                                "outcome", "Shared notes in Confluence"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.overdue").value(false));

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/decisions")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Adopt event-driven integration",
                                "contextText", "Multiple systems need loose coupling",
                                "problem", "Synchronous APIs create cascading failures",
                                "optionsText", "1) Keep sync 2) Event bus 3) Hybrid",
                                "rationale", "Event bus isolates failure domains",
                                "status", "ACCEPTED",
                                "decidedAt", LocalDate.now().toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.title").value("Adopt event-driven integration"));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/decisions").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/commitments").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/decisions").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/risks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Single region outage",
                                "likelihood", "MEDIUM",
                                "impact", "HIGH",
                                "mitigation", "Multi-region failover"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.impact").value("HIGH"));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/risks").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/achievements")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Led platform modernization kickoff",
                                "evidence", "Deck + recorded session",
                                "category", "Leadership"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Led platform modernization kickoff"));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/achievements").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        // recreate an overdue open commitment for Today surface
        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/commitments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "promiseText", "Send weekly status",
                                "dueAt", LocalDate.now().minusDays(2).toString(),
                                "status", "OPEN"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/today").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueCommitments[0].promiseText").value("Send weekly status"));

        MvcResult meetingResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/meetings")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Architecture sync",
                                "objectives", "Align on event bus rollout",
                                "agenda", "1) Status 2) Risks 3) Next steps",
                                "participants", java.util.List.of(
                                        Map.of("displayName", "VP Engineering", "roleInMeeting", "Sponsor"))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.participants.length()").value(1))
                .andReturn();
        String meetingId =
                objectMapper.readTree(meetingResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/meetings/" + meetingId + "/actions")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "description", "Publish rollout checklist",
                                "ownerName", "Pro A",
                                "dueAt", LocalDate.now().plusDays(3).toString(),
                                "promoteToCommitment", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.linkedCommitmentId").isNotEmpty());

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/meetings").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspace-templates").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].key").value("principal-architect"));

        mockMvc.perform(post("/api/v1/workspaces/" + wsB + "/templates/principal-architect")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.templateKey").value("principal-architect"))
                .andExpect(jsonPath("$.values.length()").value(3))
                .andExpect(jsonPath("$.risks.length()").value(2));

        mockMvc.perform(get("/api/v1/ai/providers").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("deterministic-local"))
                .andExpect(jsonPath("$[0].paid").value(false));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/ai/insights").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("deterministic-local"))
                .andExpect(jsonPath("$.paid").value(false))
                .andExpect(jsonPath("$.insights").isArray());
    }

    private String register(String email, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", email, "password", "password123", "displayName", name))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    private String createWorkspace(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/workspaces")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", name, "color", "#2F6F68"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
