package com.ecosentinel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class AIService {

    @Value("${ai.groq.api-key}")
    private String API_KEY;

    private final String AI_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    public String analyzeCode(String diff, String readme) {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        String prompt = "You are Sentinel AI. Analyze this GitHub Diff against the README. " +
                "Identify security risks and logic errors.\n\n" +
                "README:\n" + readme + "\n\n" +
                "DIFF:\n" + diff;

        // Build request body (OpenAI-compatible format)
        Map<String, Object> message = Map.of(
                "role", "user",
                "content", prompt
        );
        Map<String, Object> requestBody = Map.of(
                "model", "llama-3.3-70b-versatile",
                "messages", List.of(message),
                "max_tokens", 1024
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(API_KEY.trim());

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    AI_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            JsonNode root = mapper.readTree(response.getBody());
            if (root.path("choices").isEmpty()) {
                return "AI returned no analysis.";
            }
            return root.path("choices").get(0)
                    .path("message").path("content").asText();

        } catch (Exception e) {
            System.err.println("Groq API Error: " + e.getMessage());
            return "Analysis Failed: " + e.getMessage();
        }
    }
}