package com.example.opencode.llm.dto;

public record LlmChatResponseDto(
        String provider,
        String model,
        String text
) {
}



