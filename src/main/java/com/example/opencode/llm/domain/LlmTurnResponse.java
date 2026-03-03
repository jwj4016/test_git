package com.example.opencode.llm.domain;

import java.util.List;

public record LlmTurnResponse(
        String provider,
        String model,
        String text,
        List<LlmToolCall> toolCalls,
        boolean finalAnswer
) {
}



