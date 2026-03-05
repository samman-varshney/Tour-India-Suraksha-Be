package com.touristsafety.controller;

import com.touristsafety.ai.AIService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/chat")

public class ChatController {

    private final AIService aiService;

    public ChatController(AIService aiService) {
        this.aiService = aiService;
    }

    // Send a message and get AI reply
    @PostMapping
    public String chat(@RequestBody String userMessage, HttpSession session) {

        // Get chat history from session
        List<String> history = (List<String>) session.getAttribute("chatHistory");
        if (history == null) {
            history = new ArrayList<>();
        }

        // Add user message to history
        history.add("User: " + userMessage);

        // Combine history into a single prompt
        String historyPrompt = String.join("\n", history);

        // Get AI response with full history
        String aiResponse = aiService.getResponse(historyPrompt);

        // Add AI response to history
        history.add("AI: " + aiResponse);

        // Save updated history back to session
        session.setAttribute("chatHistory", history);

        return aiResponse;
    }

    // Get full chat history
    @GetMapping("/history")
    public List<String> getHistory(HttpSession session) {
        List<String> history = (List<String>) session.getAttribute("chatHistory");
        return history != null ? history : new ArrayList<>();
    }

    // Clear chat history
    @PostMapping("/clear")
    public String clearHistory(HttpSession session) {
        session.removeAttribute("chatHistory");
        return "Chat history cleared!";
    }
}