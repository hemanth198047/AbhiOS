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
class NoteIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void notesAreIsolatedAndSupportLinksAndSearch() throws Exception {
        String tokenA = register("note-a-" + UUID.randomUUID() + "@example.com", "Note A");
        String tokenB = register("note-b-" + UUID.randomUUID() + "@example.com", "Note B");
        String wsA = createWorkspace(tokenA, "A Notes");
        String wsB = createWorkspace(tokenB, "B Notes");

        MvcResult n1 = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/notes")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Event bus ADR outline",
                                "body", "Capture trade-offs for async integration",
                                "noteType", "PERMANENT",
                                "tags", "architecture,events"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Event bus ADR outline"))
                .andReturn();
        String note1 = objectMapper.readTree(n1.getResponse().getContentAsString()).get("id").asText();

        MvcResult n2 = mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/notes")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Reliability checklist",
                                "body", "Failover, retries, observability",
                                "noteType", "REFERENCE"))))
                .andExpect(status().isOk())
                .andReturn();
        String note2 = objectMapper.readTree(n2.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/workspaces/" + wsA + "/notes/" + note1 + "/links")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("targetNoteId", note2, "linkLabel", "related"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetNoteId").value(note2));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/notes?q=async")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].links.length()").value(1));

        mockMvc.perform(get("/api/v1/workspaces/" + wsA + "/notes").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/workspaces/" + wsB + "/notes").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/v1/search?workspaceId=" + wsA + "&q=async")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes[0].title").value("Event bus ADR outline"))
                .andExpect(jsonPath("$.hits[0].type").value("note"));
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
