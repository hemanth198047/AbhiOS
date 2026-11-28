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
class WorkspaceIsolationIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void registerCreatesDefaultPersonalWorkspace() throws Exception {
        String token = register("default-ws-" + UUID.randomUUID() + "@example.com", "Default");
        mockMvc.perform(get("/api/v1/workspaces").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Personal"));
    }

    @Test
    void usersCannotReadTasksFromForeignWorkspaces() throws Exception {
        String tokenA = register("alice-" + UUID.randomUUID() + "@example.com", "Alice");
        String tokenB = register("bob-" + UUID.randomUUID() + "@example.com", "Bob");

        String wsA = createWorkspace(tokenA, "Alice Space");
        String wsB = createWorkspace(tokenB, "Bob Space");

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Secret Alice task"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Secret Alice task"));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/tasks").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/tasks").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/export").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }

    @Test
    void inboxCaptureSuggestsDeterministicClassification() throws Exception {
        String token = register("capture-" + UUID.randomUUID() + "@example.com", "Capture");
        String ws = createWorkspace(token, "Personal");

        mockMvc.perform(post("/api/v1/inbox")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "text", "Prepare the architecture presentation by Friday — urgent",
                                "workspaceId", ws))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestedType").value("TASK"))
                .andExpect(jsonPath("$.suggestedPriority").value("URGENT"))
                .andExpect(jsonPath("$.suggestedDueAt").isNotEmpty());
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
