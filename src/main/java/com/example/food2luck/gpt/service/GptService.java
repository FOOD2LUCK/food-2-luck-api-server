package com.example.food2luck.gpt.service;

import com.example.food2luck.gpt.config.OpenAiConfig;
import com.example.food2luck.gpt.dto.GptResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class GptService {

    private final OpenAiConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GptService(OpenAiConfig config) {
        this.config = config;
    }

    public GptResponse ask(String question) {
        try {
            HttpClient client = HttpClient.newHttpClient();

            Map<String, Object> body = Map.of(
                    "model", "gpt-4.1-mini",
                    "messages", List.of(
                            Map.of("role", "user", "content", question)
                    )
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(
                            objectMapper.writeValueAsString(body)
                    ))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            Map<?, ?> json = objectMapper.readValue(response.body(), Map.class);

            Map<?, ?> message =
                    (Map<?, ?>) ((Map<?, ?>) ((List<?>) json.get("choices")).get(0))
                            .get("message");

            return new GptResponse(message.get("content").toString());

        } catch (Exception e) {
            throw new RuntimeException("GPT 호출 실패", e);
        }
    }
}
