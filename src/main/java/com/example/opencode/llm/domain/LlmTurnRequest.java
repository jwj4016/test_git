package com.example.opencode.llm.domain;

import com.example.opencode.tool.dto.ToolDefinitionResponse;

import java.util.List;

public record LlmTurnRequest(
        String provider,
        String model,
        String systemPrompt,
        String userMessage,
        List<LlmMessage> conversation,
        List<LlmToolResult> toolResults,
        List<ToolDefinitionResponse> tools
) {
}



