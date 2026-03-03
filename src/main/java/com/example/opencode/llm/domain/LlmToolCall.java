package com.example.opencode.llm.domain;

import java.util.Map;

public record LlmToolCall(
        String name,
        Map<String, Object> arguments
) {
}



