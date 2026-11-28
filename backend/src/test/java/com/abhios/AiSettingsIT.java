package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class AiSettingsIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void freeModelsCatalogAndSettingsDefaultToDeterministic() throws Exception {
        String token = register("ai-" + UUID.randomUUID() + "@example.com", "AI User");
        String ws = createWorkspace(token, "AI Space");

        mockMvc.perform(get("/api/v1/ai/settings").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autoSelect").value(true))
                .andExpect(jsonPath("$.profile").value("ZERO_COST"))
                .andExpect(jsonPath("$.active.paid").value(false))
                .andExpect(jsonPath("$.active.providerId").value("deterministic-local"));

        mockMvc.perform(get("/api/v1/ai/models").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.models[0].id").value("builtin"))
                .andExpect(jsonPath("$.models[0].available").value(true))
                .andExpect(jsonPath("$.models[0].free").value(true))
                .andExpect(jsonPath("$.active.modelId").value("builtin"));

        mockMvc.perform(put("/api/v1/ai/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "profile", "ZERO_COST",
                                "autoSelect", true,
                                "preferredProvider", "deterministic-local",
                                "preferredModel", "builtin",
                                "ollamaBaseUrl", "http://127.0.0.1:11434"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredModel").value("builtin"));

        mockMvc.perform(post("/api/v1/ai/models/refresh").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active.paid").value(false));

        mockMvc.perform(post("/api/v1/workspaces/" + ws + "/ai/assist")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("kind", "SUGGEST_NEXT", "input", "Ship architecture notes"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paid").value(false))
                .andExpect(jsonPath("$.output").isNotEmpty());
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
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asText();
    }
}
