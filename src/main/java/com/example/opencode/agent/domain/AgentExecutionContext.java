package com.example.opencode.agent.domain;

import com.example.opencode.agent.dto.AgentToolCallTrace;
import com.example.opencode.llm.domain.LlmMessage;
import com.example.opencode.llm.domain.LlmToolResult;

import java.util.ArrayList;
import java.util.List;

public class AgentExecutionContext {
    private final List<AgentToolCallTrace> traces = new ArrayList<>();
    private final List<LlmMessage> conversation = new ArrayList<>();
    private final List<LlmToolResult> toolResults = new ArrayList<>();

    public List<AgentToolCallTrace> traces() {
        return traces;
    }

    public List<LlmMessage> conversation() {
        return conversation;
    }

    public List<LlmToolResult> toolResults() {
        return toolResults;
    }
}



