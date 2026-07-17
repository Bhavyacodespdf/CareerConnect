package com.careerconnect.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * ADAPTER: translates our ChatMessage list into Ollama's /api/chat JSON and
 * maps every transport/runtime failure to ChatUnavailableException.
 * Plain Java (java.net.http + Jackson) — constructible in a unit test
 * without Spring. Configuration is injected, never hard-coded (NFR-06).
 */
public class OllamaChatClient implements ChatClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaChatClient.class);

    private final String baseUrl;
    private final String model;
    private final Duration readTimeout;
    private final HttpClient http;
    private final ObjectMapper mapper;

    public OllamaChatClient(String baseUrl, String model,
                            int connectTimeoutSeconds, int readTimeoutSeconds,
                            ObjectMapper mapper) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.model = model;
        this.readTimeout = Duration.ofSeconds(readTimeoutSeconds);
        this.mapper = mapper;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .build();
    }

    @Override
    public String chat(List<ChatMessage> messages) {
        String body = buildRequestJson(messages);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/chat"))
                .timeout(readTimeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                // Typical when the configured model is not pulled (section 8.8: model not installed)
                log.error("Ollama returned 404 - model '{}' may not be installed. Run: ollama pull {}",
                        model, model);
                throw new ChatUnavailableException(
                        "The configured model is not available on the Ollama server.");
            }
            if (response.statusCode() != 200) {
                log.error("Ollama returned HTTP {} for model '{}'", response.statusCode(), model);
                throw new ChatUnavailableException(
                        "The AI assistant runtime returned an unexpected error.");
            }
            return extractContent(response.body());
        } catch (IOException e) {
            // Connection refused (Ollama not running) or read timeout (section 8.8)
            log.error("Ollama integration failure ({}): {}", e.getClass().getSimpleName(), e.getMessage());
            throw new ChatUnavailableException(
                    "The AI assistant is currently unavailable. Please try again later.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ChatUnavailableException("The AI assistant request was interrupted.", e);
        }
    }

    private String buildRequestJson(List<ChatMessage> messages) {
        ObjectNode root = mapper.createObjectNode();
        root.put("model", model);
        root.put("stream", false);
        ArrayNode arr = root.putArray("messages");
        for (ChatMessage m : messages) {
            ObjectNode node = arr.addObject();
            node.put("role", m.role());
            node.put("content", m.content());
        }
        return root.toString();
    }

    private String extractContent(String responseBody) {
        try {
            JsonNode root = mapper.readTree(responseBody);
            JsonNode content = root.path("message").path("content");
            return content.isMissingNode() ? "" : content.asText("");
        } catch (IOException e) {
            log.error("Could not parse Ollama response: {}", e.getMessage());
            throw new ChatUnavailableException("The AI assistant returned an unreadable response.", e);
        }
    }

    public String getModel() { return model; }
}
