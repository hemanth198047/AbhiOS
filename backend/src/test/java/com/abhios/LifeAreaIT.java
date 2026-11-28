package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class LifeAreaIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void lifeAreaItemsAreWorkspaceIsolated() throws Exception {
        String tokenA = register("life-a-" + UUID.randomUUID() + "@example.com", "Life A");
        String tokenB = register("life-b-" + UUID.randomUUID() + "@example.com", "Life B");
        String wsA = createWorkspace(tokenA, "A Life");
        String wsB = createWorkspace(tokenB, "B Life");

        MvcResult created = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/life/finance")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Review monthly budget",
                                "notes", "Phase 7 depth",
                                "status", "OPEN",
                                "category", "bills",
                                "amount", 1200,
                                "unit", "INR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.area").value("FINANCE"))
                .andExpect(jsonPath("$.title").value("Review monthly budget"))
                .andExpect(jsonPath("$.amount").value(1200))
                .andExpect(jsonPath("$.category").value("bills"))
                .andReturn();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/life/finance/summary")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openCount").value(1))
                .andExpect(jsonPath("$.amountSum").value(1200));
        String itemId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/life/finance").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/life/finance").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(itemId));

        mockMvc.perform(put("/api/v1/workspaces/" + wsA + "/life/finance/" + itemId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Review monthly budget",
                                "notes", "Updated",
                                "status", "DONE",
                                "excludeFromAi", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.excludeFromAi").value(true));

        mockMvc.perform(post("/api/v1/workspaces/" + wsB + "/life/health")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Walk 20 minutes"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.area").value("HEALTH"));
    }

    private String register(String email, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", email, "password", "password123", "displayName", name))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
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
