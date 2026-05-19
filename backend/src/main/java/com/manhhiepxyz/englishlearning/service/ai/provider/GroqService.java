package com.manhhiepxyz.englishlearning.service.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manhhiepxyz.englishlearning.config.AIConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.function.Consumer;

/**
 * ✅ FIXED: Groq AI Service with proper JSON mode handling
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GroqService {

    private final AIConfig aiConfig;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    /**
     * Generate text response
     */
    public String generate(String prompt) throws Exception {
        return generateWithRetry(prompt, false);
    }

    /**
     * Generate JSON response
     */
    public String generateJSON(String prompt) throws Exception {
        return generateWithRetry(prompt, true);
    }

    /**
     * Main generation with retry
     */
    private String generateWithRetry(String prompt, boolean jsonMode) throws Exception {
        int maxRetries = 3;
        int retryCount = 0;
        long waitTime = 2000;

        while (true) {
            try {
                return callGroqAPI(prompt, jsonMode);
                
            } catch (Exception e) {
                retryCount++;
                
                if (retryCount > maxRetries) {
                    log.error("Groq API failed after {} retries", maxRetries);
                    throw new Exception("Groq API exhausted all retries", e);
                }

                String errorMsg = e.getMessage().toLowerCase();
                if (errorMsg.contains("429") || errorMsg.contains("5")) {
                    log.warn("Groq rate limit/error, retry {}/{} after {}ms", 
                        retryCount, maxRetries, waitTime);
                    Thread.sleep(waitTime);
                    waitTime *= 2;
                } else {
                    throw e;
                }
            }
        }
    }

    /**
     * ✅ FIXED: Call Groq API with proper JSON mode
     */
    private String callGroqAPI(String prompt, boolean jsonMode) throws Exception {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getGroq().getModel());
        requestBody.put("temperature", aiConfig.getGroq().getTemperature());
        requestBody.put("max_tokens", aiConfig.getGroq().getMaxTokens());

        // ✅ FIX: Add "json" keyword to prompt when using JSON mode
        String finalPrompt = prompt;
        if (jsonMode) {
            // Groq requires the word "json" in the prompt when using json_object mode
            if (!prompt.toLowerCase().contains("json")) {
                finalPrompt = "Return your response as valid JSON format.\n\n" + prompt;
            }
            requestBody.put("response_format", Map.of("type", "json_object"));
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", finalPrompt));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + aiConfig.getGroq().getApiKey())
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        log.debug("Calling Groq API with model: {} (JSON mode: {})", 
            aiConfig.getGroq().getModel(), jsonMode);
        
        HttpResponse<String> response = httpClient.send(request, 
            HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception("Groq API error (" + response.statusCode() + "): " 
                + response.body());
        }

        return extractTextFromResponse(response.body());
    }

    /**
     * Extract text from Groq response
     */
    private String extractTextFromResponse(String responseBody) throws Exception {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            if (content.isEmpty()) {
                throw new Exception("Empty response from Groq");
            }

            return content.trim();

        } catch (Exception e) {
            log.error("Failed to parse Groq response: {}", responseBody);
            throw new Exception("Invalid Groq response format", e);
        }
    }

    /**
     * Streaming chat (OpenAI-compatible SSE) — dùng khi Gemini quá tải.
     */
    public void streamChat(String systemInstruction,
                           String userMessage,
                           Consumer<String> onChunk,
                           Runnable onComplete,
                           Consumer<Exception> onError) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getGroq().getModel());
        requestBody.put("temperature", aiConfig.getGroq().getTemperature());
        requestBody.put("max_tokens", Math.min(aiConfig.getGroq().getMaxTokens(), 4096));
        requestBody.put("stream", true);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemInstruction),
                Map.of("role", "user", "content", userMessage)));

        int maxRetries = 2;
        long waitMs = 1500;
        Exception lastError = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                streamChatOnce(requestBody, onChunk);
                onComplete.run();
                return;
            } catch (Exception e) {
                lastError = e;
                String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
                boolean retryable = msg.contains("429") || msg.contains("503")
                        || msg.contains("500") || msg.contains("502");
                if (!retryable || attempt >= maxRetries) {
                    break;
                }
                log.warn("Groq stream retry {}/{}: {}", attempt, maxRetries, e.getMessage());
                try {
                    Thread.sleep(waitMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    onError.accept(new Exception("Đã hủy yêu cầu AI", ie));
                    return;
                }
                waitMs *= 2;
            }
        }

        onError.accept(lastError != null ? lastError : new Exception("Groq streaming failed"));
    }

    private void streamChatOnce(Map<String, Object> requestBody, Consumer<String> onChunk) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + aiConfig.getGroq().getApiKey())
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        log.debug("Streaming Groq chat with model: {}", aiConfig.getGroq().getModel());
        HttpResponse<InputStream> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() != 200) {
            String errorBody = new String(response.body().readAllBytes());
            throw new Exception("Groq API error (" + response.statusCode() + "): " + errorBody);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data: ")) {
                    continue;
                }
                String data = line.substring(6).trim();
                if (data.isEmpty() || "[DONE]".equals(data)) {
                    continue;
                }
                try {
                    JsonNode root = objectMapper.readTree(data);
                    JsonNode choices = root.path("choices");
                    if (!choices.isArray() || choices.isEmpty()) {
                        continue;
                    }
                    JsonNode delta = choices.get(0).path("delta").path("content");
                    if (!delta.isMissingNode() && !delta.isNull()) {
                        String text = delta.asText();
                        if (!text.isEmpty()) {
                            onChunk.accept(text);
                        }
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse Groq SSE chunk: {}", data, e);
                }
            }
        }
    }

    /**
     * Health check
     */
    public boolean isAvailable() {
        try {
            generate("test");
            return true;
        } catch (Exception e) {
            log.error("Groq health check failed: {}", e.getMessage());
            return false;
        }
    }
}
