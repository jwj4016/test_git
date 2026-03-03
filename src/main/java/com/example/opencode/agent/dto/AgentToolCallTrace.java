package com.example.opencode.agent.dto;

import java.util.Map;

public record AgentToolCallTrace(
        String toolName,
        Map<String, Object> arguments,
        Object result
) {
}



