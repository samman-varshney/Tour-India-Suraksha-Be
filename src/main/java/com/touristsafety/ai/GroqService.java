package com.touristsafety.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GroqService implements AIService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${groq.model}")
    private String model;

    private final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Override
    public String getResponse(String historyPrompt) {  // <-- renamed to show it's full chat history

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);

        // Send full history to AI
        body.put("messages", List.of(
                Map.of("role", "system", "content", Prompt.SYSTEM_PROMPT),
                Map.of("role", "user", "content", historyPrompt)
        ));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(API_URL, entity, Map.class);

        List choices = (List) response.getBody().get("choices");
        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");

        return message.get("content").toString();
    }
}