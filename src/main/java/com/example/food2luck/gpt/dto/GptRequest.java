package com.example.food2luck.gpt.dto;

import java.util.List;

/** history: earlier turns, oldest first, each {"role": "user"|"assistant", "content": "..."}. */
public record GptRequest(
        String question,
        List<Turn> history
) {
    public record Turn(String role, String content) {}
}
