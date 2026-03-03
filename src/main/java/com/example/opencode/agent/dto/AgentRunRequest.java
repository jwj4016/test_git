package com.example.opencode.agent.dto;

import jakarta.validation.constraints.NotBlank;

public record AgentRunRequest(
        @NotBlank String message,
        Integer maxToolCalls,
        Boolean allowDestructiveTools,
        String llmProvider,
        String llmModel
) {
}



