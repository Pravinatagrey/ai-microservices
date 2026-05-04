package com.ai_service.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ai_service.service.OpenAIService;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final OpenAIService aiService;

    public AiController(OpenAIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {

        String query = (String) request.get("query");

        List<Map<String, String>> documents = (List<Map<String, String>>) request.getOrDefault("documents", List.of());

        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Query cannot be empty"));
        }

        Map<String, Object> response = aiService.getAiResponse(query, documents);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of("status", "AI service is running"));
    }
}