package com.ai_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    public OpenAIService(WebClient webClient) {
        this.webClient = webClient;
    }

    public Map<String, Object> getAiResponse(String query, List<Map<String, String>> documents) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "api_key", apiKey,
                    "query", query,
                    "documents", documents);

            // 🔍 log what we are sending
            System.out.println("=== Groq Request ===");
            System.out.println("URL : " + apiUrl);
            System.out.println("Query : " + query);

            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            System.out.println("=== Groq Response ===");
            System.out.println(response);

            return objectMapper.readValue(response, Map.class);

        } catch (WebClientResponseException ex) {
            System.out.println("=== Groq HTTP Error ===");
            System.out.println("Status : " + ex.getStatusCode());
            System.out.println("Body : " + ex.getResponseBodyAsString());
            return null;

        } catch (Exception ex) {
            // 🔴 shows any other error
            System.out.println("=== Unexpected Error ===");
            ex.printStackTrace();
            return null;
        }
    }

    public List<Map<String, String>> getDocuments(List<String> documents) {
        List<Map<String, String>> list = new ArrayList<>();
        for (String document : documents) {
            Map<String, String> map = new HashMap<>();
            map.put("text", document);
            list.add(map);
        }
        return list;
    }

    @PostConstruct
    public void init() {
        System.out.println("=== Groq Config Check ===");
        System.out.println("URL : [" + apiUrl + "]");
        System.out.println("API Key : [" + apiKey + "]");
    }
}