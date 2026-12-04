package com.example.food2luck.gpt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiConfig {

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4.1-mini}")
    private String model;

    public String getApiKey() { return apiKey; }

    public String getModel() { return model; }

    public boolean hasKey() { return apiKey != null && !apiKey.isBlank(); }
}
