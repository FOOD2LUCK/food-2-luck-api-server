package com.example.food2luck.gpt.dto;

/** mode is "ai" when OpenAI answered, "basic" when the server answered from its own data. */
public record GptResponse(
        String answer,
        String mode
) {}
