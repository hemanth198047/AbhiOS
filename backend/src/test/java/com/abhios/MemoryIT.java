package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class MemoryIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void memoryIsWorkspaceScopedAndFeedsAssist() throws Exception {
        String tokenA = register("mem-a-" + UUID.randomUUID() + "@example.com", "Mem A");
        String tokenB = register("mem-b-" + UUID.randomUUID() + "@example.com", "Mem B");
        String wsA = firstWorkspace(tokenA);
        String wsB = firstWorkspace(tokenB);

        MvcResult created = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/ai/memory")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "kind", "PREFERENCE",
                                "content", "Prefer morning deep work blocks",
                                "sensitivity", "PERSONAL"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Prefer morning deep work blocks"))
                .andReturn();
        String memoryId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/ai/memory").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/ai/assist")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("kind", "SUGGEST_NEXT", "input", "Plan tomorrow"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.output").isNotEmpty());

        mockMvc.perform(delete("/api/v1/workspaces/" + wsA + "/ai/memory/" + memoryId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/ai/memory").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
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

    private String firstWorkspace(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/workspaces").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asText();
    }
}
