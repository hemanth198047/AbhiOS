package com.abhios;

import static org.junit.jupiter.api.Assertions.assertTrue;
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
class IntegrationIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void icsImportExportAndDisableDoesNotBreakCore() throws Exception {
        String token = register("ics-" + UUID.randomUUID() + "@example.com", "Ics User");
        String ws = createWorkspace(token, "ICS Workspace");

        mockMvc.perform(get("/api/v1/workspaces/" + ws + "/integrations").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.key=='ics-calendar')].localOnly").value(org.hamcrest.Matchers.hasItem(true)))
                .andExpect(jsonPath("$[?(@.key=='ics-calendar')].enabled").value(org.hamcrest.Matchers.hasItem(false)))
                .andExpect(jsonPath("$[?(@.key=='google-calendar')].localOnly").value(org.hamcrest.Matchers.hasItem(false)));

        String ics = """
                BEGIN:VCALENDAR
                VERSION:2.0
                BEGIN:VEVENT
                UID:test-event@abhios
                DTSTART:20261128T100000Z
                DTEND:20261128T110000Z
                SUMMARY:Imported focus block
                CATEGORIES:FOCUS
                END:VEVENT
                END:VCALENDAR
                """;

        mockMvc.perform(post("/api/v1/workspaces/" + ws + "/integrations/ics/import")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("ics", ics))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1));

        mockMvc.perform(get("/api/v1/workspaces/" + ws + "/integrations").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.key=='ics-calendar')].enabled").value(org.hamcrest.Matchers.hasItem(true)));

        MvcResult export = mockMvc.perform(get("/api/v1/workspaces/" + ws + "/integrations/ics/export")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        String exported = export.getResponse().getContentAsString();
        assertTrue(exported.contains("Imported focus block"));
        assertTrue(exported.contains("BEGIN:VEVENT"));

        // Disable integration — core calendar list and ICS export must still work
        mockMvc.perform(put("/api/v1/workspaces/" + ws + "/integrations/ics-calendar/enabled")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(get("/api/v1/workspaces/" + ws + "/calendar").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/workspaces/" + ws + "/integrations/ics/export")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // Workspace isolation
        String tokenB = register("ics-b-" + UUID.randomUUID() + "@example.com", "Other");
        mockMvc.perform(get("/api/v1/workspaces/" + ws + "/integrations").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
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
