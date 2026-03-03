package com.example.opencode.llm.dto;

import jakarta.validation.constraints.NotBlank;

public record LlmChatRequestDto(
        String provider,
        String model,
        String systemPrompt,
        @NotBlank String message
) {
}



