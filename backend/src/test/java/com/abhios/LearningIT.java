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
class LearningIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void skillsRoadmapsAndFlashcardsStayIsolated() throws Exception {
        String tokenA = register("learn-a-" + UUID.randomUUID() + "@example.com", "Learn A");
        String tokenB = register("learn-b-" + UUID.randomUUID() + "@example.com", "Learn B");
        String wsA = createWorkspace(tokenA, "A Learn");
        createWorkspace(tokenB, "B Learn");

        MvcResult skillResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/skills")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "System design",
                                "category", "Architecture",
                                "currentLevel", 4,
                                "targetLevel", 8))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("System design"))
                .andReturn();
        String skillId = objectMapper.readTree(skillResult.getResponse().getContentAsString()).get("id").asText();

        MvcResult roadmapResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/learning-roadmaps")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Deepen distributed systems",
                                "objective", "Own event-driven designs confidently",
                                "skillId", skillId))))
                .andExpect(status().isOk())
                .andReturn();
        String roadmapId =
                objectMapper.readTree(roadmapResult.getResponse().getContentAsString()).get("id").asText();

        MvcResult milestoneResult = mockMvc.perform(
                        post("/api/v1/workspaces/" + wsA + "/learning-roadmaps/" + roadmapId + "/milestones")
                                .header("Authorization", "Bearer " + tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        Map.of("title", "Read Designing Data-Intensive Applications ch 1-5"))))
                .andExpect(status().isOk())
                .andReturn();
        String milestoneId =
                objectMapper.readTree(milestoneResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/learning-milestones/" + milestoneId + "/complete")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        MvcResult cardResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/flashcards")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "frontText", "What is the CAP theorem?",
                                "backText", "Consistency, Availability, Partition tolerance trade-offs",
                                "skillId", skillId))))
                .andExpect(status().isOk())
                .andReturn();
        String cardId = objectMapper.readTree(cardResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/flashcards/due").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(cardId));

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/flashcards/" + cardId + "/review")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quality", 4))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repetitions").value(1))
                .andExpect(jsonPath("$.intervalDays").value(1));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/skills").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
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
                        .content(objectMapper.writeValueAsString(Map.of("name", name, "color", "#5C4B7A"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
