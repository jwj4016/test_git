package com.example.opencode.agent.dto;

import java.util.List;

public record AgentRunResponse(
        String mode,
        String finalText,
        int toolCallsUsed,
        List<AgentToolCallTrace> toolCalls
) {
}



