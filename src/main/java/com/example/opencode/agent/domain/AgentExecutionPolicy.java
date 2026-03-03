package com.example.opencode.agent.domain;

public record AgentExecutionPolicy(
        int maxToolCalls,
        boolean allowDestructiveTools
) {
}



