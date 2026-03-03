package com.example.opencode.agent.application;

import com.example.opencode.agent.domain.AgentExecutionContext;
import com.example.opencode.tool.dto.ToolDefinitionResponse;
import com.example.opencode.llm.domain.LlmTurnResponse;

import java.util.List;

public interface AgentPlanner {
    LlmTurnResponse planNext(AgentPlanInput input);

    record AgentPlanInput(
            String provider,
            String model,
            String userMessage,
            List<ToolDefinitionResponse> tools,
            AgentExecutionContext context
    ) {
    }
}



