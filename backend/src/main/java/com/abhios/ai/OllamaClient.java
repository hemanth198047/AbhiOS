package com.abhios.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Duration connectTimeout;
    private final Duration readTimeout;

    public OllamaClient(
            @Value("${abhios.ai.ollama.connect-timeout-ms:800}") long connectTimeoutMs,
            @Value("${abhios.ai.ollama.read-timeout-ms:45000}") long readTimeoutMs) {
        this.connectTimeout = Duration.ofMillis(connectTimeoutMs);
        this.readTimeout = Duration.ofMillis(readTimeoutMs);
    }

    public boolean isReachable(String baseUrl) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(trimSlash(baseUrl) + "/api/tags"))
                    .timeout(connectTimeout)
                    .GET()
                    .build();
            HttpResponse<String> res = client(connectTimeout).send(req, HttpResponse.BodyHandlers.ofString());
            return res.statusCode() >= 200 && res.statusCode() < 300;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> listInstalledModels(String baseUrl) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(trimSlash(baseUrl) + "/api/tags"))
                    .timeout(connectTimeout)
                    .GET()
                    .build();
            HttpResponse<String> res = client(connectTimeout).send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() < 200 || res.statusCode() >= 300) {
                return List.of();
            }
            JsonNode root = objectMapper.readTree(res.body());
            JsonNode models = root.path("models");
            List<String> names = new ArrayList<>();
            if (models.isArray()) {
                for (JsonNode m : models) {
                    String name = m.path("name").asText(null);
                    if (name != null && !name.isBlank()) {
                        names.add(name);
                    }
                }
            }
            return names;
        } catch (Exception e) {
            log.debug("Ollama tags probe failed for {}: {}", baseUrl, e.toString());
            return List.of();
        }
    }

    public Optional<String> chat(String baseUrl, String model, String system, String user) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("stream", false);
            body.put(
                    "messages",
                    List.of(
                            Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", user)));
            String json = objectMapper.writeValueAsString(body);
            HttpRequest req = HttpRequest.newBuilder(URI.create(trimSlash(baseUrl) + "/api/chat"))
                    .timeout(readTimeout)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = client(readTimeout).send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() < 200 || res.statusCode() >= 300) {
                log.warn("Ollama chat failed status={} body={}", res.statusCode(), truncate(res.body()));
                return Optional.empty();
            }
            JsonNode root = objectMapper.readTree(res.body());
            String content = root.path("message").path("content").asText(null);
            if (content == null || content.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(content.trim());
        } catch (Exception e) {
            log.warn("Ollama chat error: {}", e.toString());
            return Optional.empty();
        }
    }

    private static HttpClient client(Duration timeout) {
        return HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    private static String trimSlash(String baseUrl) {
        String u = baseUrl == null ? "" : baseUrl.trim();
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        return u;
    }

    private static String truncate(String s) {
        if (s == null) return "";
        return s.length() > 200 ? s.substring(0, 200) + "…" : s;
    }
}
