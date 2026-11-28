package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class GoalosIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void goalsStayIsolatedAndSupportKrMilestoneAndTaskLink() throws Exception {
        String tokenA = register("goal-a-" + UUID.randomUUID() + "@example.com", "Goal A");
        String tokenB = register("goal-b-" + UUID.randomUUID() + "@example.com", "Goal B");
        String wsA = createWorkspace(tokenA, "A Space");
        String wsB = createWorkspace(tokenB, "B Space");

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/life-domains/seed-defaults")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").isNotEmpty());

        MvcResult goalResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/goals")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Improve communication",
                                "category", "LEADERSHIP",
                                "measurementType", "QUALITATIVE",
                                "statement", "Become clearer in stakeholder conversations"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Improve communication"))
                .andReturn();
        String goalId = objectMapper.readTree(goalResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/goals").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/goals/" + goalId + "/key-results")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "Run 4 practice conversations", "targetValue", 4, "currentValue", 0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Run 4 practice conversations"));

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/goals/" + goalId + "/milestones")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Complete week 4 checkpoint"))))
                .andExpect(status().isOk());

        MvcResult taskResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "Practice difficult conversation", "priority", "HIGH"))))
                .andExpect(status().isOk())
                .andReturn();
        String taskId = objectMapper.readTree(taskResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/goals/" + goalId + "/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("taskId", taskId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/priorities").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].score").isNumber())
                .andExpect(jsonPath("$[0].reasons").isArray());

        mockMvc.perform(get("/api/v1/today").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topPriorities").isArray())
                .andExpect(jsonPath("$.goalsNeedingAttention").isArray());

        mockMvc.perform(get("/api/v1/reviews/daily").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("daily"));

        mockMvc.perform(get("/api/v1/reviews/weekly?workspaceId=" + wsA).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("weekly"));

        // ensure B workspace still empty of A's goals
        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/goals").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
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
