package com.careerai.tracker.service;

import com.careerai.tracker.dto.AiAnalyzeResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class HuggingFaceAiService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiToken;
    private final String model;

    public HuggingFaceAiService(ObjectMapper objectMapper,
                                 @Value("${huggingface.api.token:}") String apiToken,
                                 @Value("${huggingface.api.model:microsoft/phi-3-mini-4k-instruct}") String model) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.objectMapper = objectMapper;
        this.apiToken = apiToken;
        this.model = model;
    }

    public AiAnalyzeResponse analyze(String text) {
        if (apiToken == null || apiToken.isBlank()) {
            // Keep the endpoint usable for local development without secrets.
            AiAnalyzeResponse fallback = new AiAnalyzeResponse();
            fallback.setKeySkills(List.of());
            fallback.setFeedback("HuggingFace API token is not configured. Set `HUGGINGFACE_API_TOKEN` to enable AI feedback.");
            return fallback;
        }

        String prompt = """
                Analyze the following resume/job description text and extract:
                1) Key skills (as a JSON array of up to 10 short strings)
                2) Practical feedback (3-5 bullet points) tailored to the text

                Return ONLY valid JSON in the shape:
                {"keySkills":[...],"feedback":"..."}

                Text:
                %s
                """.formatted(text);

        String url = "https://api-inference.huggingface.co/models/" + model;
        JsonNode requestJson = objectMapper.createObjectNode()
                .put("inputs", prompt)
                .set("parameters", objectMapper.createObjectNode()
                        .put("max_new_tokens", 220)
                        .put("temperature", 0.2)
                        .put("return_full_text", false));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString(requestJson.toString()))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                AiAnalyzeResponse err = new AiAnalyzeResponse();
                err.setKeySkills(List.of());
                err.setFeedback("HuggingFace request failed with status " + response.statusCode());
                return err;
            }

            String body = response.body();
            JsonNode root = objectMapper.readTree(body);

            String generatedText = extractGeneratedText(root);

            // If the model obeys the instruction, generatedText may already be JSON.
            AiAnalyzeResponse result = parseJsonResult(generatedText);
            if (result != null) {
                return result;
            }

            // Fallback: try parsing the entire response as JSON shape.
            if (root.has("keySkills") || root.has("feedback")) {
                return parseJsonResult(root.toString());
            }

            AiAnalyzeResponse fallback = new AiAnalyzeResponse();
            fallback.setKeySkills(List.of());
            fallback.setFeedback("AI returned an unexpected format. Raw output: " + generatedText);
            return fallback;
        } catch (IOException | InterruptedException e) {
            AiAnalyzeResponse fallback = new AiAnalyzeResponse();
            fallback.setKeySkills(List.of());
            fallback.setFeedback("AI analysis failed: " + e.getMessage());
            Thread.currentThread().interrupt();
            return fallback;
        }
    }

    private String extractGeneratedText(JsonNode root) {
        // HuggingFace inference API often returns: [{generated_text: "..."}]
        if (root.isArray() && root.size() > 0) {
            JsonNode first = root.get(0);
            JsonNode gt = first.get("generated_text");
            if (gt != null && gt.isTextual()) {
                return gt.asText();
            }
        }

        JsonNode gt = root.get("generated_text");
        if (gt != null && gt.isTextual()) {
            return gt.asText();
        }

        // Sometimes it returns plain text.
        if (root.isTextual()) {
            return root.asText();
        }
        return root.toString();
    }

    private AiAnalyzeResponse parseJsonResult(String jsonLike) {
        try {
            String trimmed = jsonLike == null ? "" : jsonLike.trim();
            if (trimmed.isEmpty()) {
                return null;
            }

            // Attempt direct parse first.
            JsonNode node = objectMapper.readTree(trimmed);
            if (node == null) return null;

            JsonNode keySkillsNode = node.get("keySkills");
            JsonNode feedbackNode = node.get("feedback");
            if (keySkillsNode == null || feedbackNode == null) {
                return null;
            }

            List<String> skills = new ArrayList<>();
            if (keySkillsNode.isArray()) {
                Iterator<JsonNode> it = keySkillsNode.elements();
                while (it.hasNext()) {
                    JsonNode s = it.next();
                    if (s.isTextual()) skills.add(s.asText());
                }
            }

            AiAnalyzeResponse resp = new AiAnalyzeResponse();
            resp.setKeySkills(skills);
            resp.setFeedback(feedbackNode.asText());
            return resp;
        } catch (Exception ignore) {
            return null;
        }
    }
}

