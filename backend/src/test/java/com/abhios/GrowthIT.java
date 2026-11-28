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
class GrowthIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void habitsAndJournalsAreIsolatedPerWorkspaceAndUser() throws Exception {
        String tokenA = register("hab-a-" + UUID.randomUUID() + "@example.com", "Hab A");
        String tokenB = register("hab-b-" + UUID.randomUUID() + "@example.com", "Hab B");
        String wsA = createWorkspace(tokenA, "A Growth");
        String wsB = createWorkspace(tokenB, "B Growth");

        MvcResult habitResult = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/habits")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Morning stretch",
                                "cadence", "DAILY",
                                "targetPerPeriod", 1))))
                .andExpect(status().isOk())
                .andReturn();
        String habitId = objectMapper.readTree(habitResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/habits/" + habitId + "/logs")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("completed", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/habits").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/journal")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "entryType", "DAILY",
                                "body", "Private reflection about patience.",
                                "excludeFromAi", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excludeFromAi").value(true));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/journal").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/journal").header("Authorization", "Bearer " + tokenB))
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
                        .content(objectMapper.writeValueAsString(Map.of("name", name, "color", "#8B5E34"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
