package com.abhios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
class DailyUseIT {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void tasksCalendarInboxSearchNotificationsAndReviews() throws Exception {
        String token = register("daily-" + UUID.randomUUID() + "@example.com", "Daily");
        String ws = firstWorkspace(token);

        MvcResult task = mockMvc.perform(post("/api/v1/workspaces/" + ws + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title",
                                "Ship completion polish",
                                "priority",
                                "HIGH",
                                "dueAt",
                                Instant.now().minus(1, ChronoUnit.DAYS).toString()))))
                .andExpect(status().isOk())
                .andReturn();
        String taskId = objectMapper.readTree(task.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(put("/api/v1/workspaces/" + ws + "/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title",
                                "Ship completion polish",
                                "notes",
                                "edited",
                                "status",
                                "IN_PROGRESS",
                                "priority",
                                "URGENT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
        Instant end = start.plus(1, ChronoUnit.HOURS);
        MvcResult event = mockMvc.perform(post("/api/v1/workspaces/" + ws + "/calendar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "Focus block", "startsAt", start.toString(), "endsAt", end.toString()))))
                .andExpect(status().isOk())
                .andReturn();
        String eventId = objectMapper.readTree(event.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(delete("/api/v1/workspaces/" + ws + "/calendar/" + eventId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        MvcResult inbox = mockMvc.perform(post("/api/v1/inbox")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("text", "Learn Rust ownership model", "workspaceId", ws))))
                .andExpect(status().isOk())
                .andReturn();
        String inboxId = objectMapper.readTree(inbox.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/inbox/" + inboxId + "/process")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("action", "CREATE_NOTE", "workspaceId", ws))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processedEntityType").value("NOTE"));

        mockMvc.perform(get("/api/v1/search")
                        .param("workspaceId", ws)
                        .param("q", "completion")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hits").isArray());

        mockMvc.perform(get("/api/v1/notifications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").isNumber());

        mockMvc.perform(get("/api/v1/automation/insights").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rules").isArray());

        mockMvc.perform(post("/api/v1/reviews/save")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("type", "daily", "workspaceId", ws, "answers", "Closed the day well."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(true));

        mockMvc.perform(put("/api/v1/workspaces/" + ws)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Daily Ops", "color", "#315e50"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Daily Ops"));

        mockMvc.perform(post("/api/v1/workspaces/" + ws + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title",
                                "Recurring standup prep",
                                "priority",
                                "MEDIUM",
                                "recurrence",
                                "WEEKLY",
                                "dueAt",
                                Instant.now().plus(1, ChronoUnit.DAYS).toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recurrence").value("WEEKLY"));

        mockMvc.perform(post("/api/v1/workspaces/" + ws + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "Subtask detail", "parentTaskId", taskId, "priority", "LOW"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parentTaskId").value(taskId));

        mockMvc.perform(delete("/api/v1/workspaces/" + ws + "/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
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
