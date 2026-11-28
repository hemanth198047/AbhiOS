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
class CalendarIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void calendarEventsAreWorkspaceIsolatedAndCapacityDetectsOverlap() throws Exception {
        String tokenA = register("cal-a-" + UUID.randomUUID() + "@example.com", "Cal A");
        String tokenB = register("cal-b-" + UUID.randomUUID() + "@example.com", "Cal B");
        String wsA = createWorkspace(tokenA, "A Cal");
        createWorkspace(tokenB, "B Cal");

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/calendar")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Focus block",
                                "startsAt", "2026-11-28T04:00:00Z",
                                "endsAt", "2026-11-28T06:00:00Z",
                                "eventType", "FOCUS"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Focus block"));

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/calendar")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Stakeholder sync",
                                "startsAt", "2026-11-28T05:00:00Z",
                                "endsAt", "2026-11-28T07:00:00Z",
                                "eventType", "MEETING"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/calendar")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/capacity?workspaceIds=" + wsA + "&day=2026-11-28")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overcommitted").value(true))
                .andExpect(jsonPath("$.conflicts").isArray());

        mockMvc.perform(get("/api/v1/today").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todaysEvents").isArray())
                .andExpect(jsonPath("$.capacity").exists());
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
                        .content(objectMapper.writeValueAsString(Map.of("name", name, "color", "#3D5A80"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
