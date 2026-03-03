package com.example.opencode.agent.support;

import com.example.opencode.agent.dto.AgentToolCallTrace;
import com.example.opencode.agent.domain.AgentExecutionContext;
import com.example.opencode.agent.domain.AgentExecutionPolicy;
import com.example.opencode.shared.exception.ApiException;
import com.example.opencode.llm.domain.LlmToolCall;
import com.example.opencode.llm.domain.LlmToolResult;
import com.example.opencode.tool.application.ToolInvoker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

@Component
public class AgentToolExecutor {
    private static final Set<String> DESTRUCTIVE_TOOLS = Set.of("delete_file");

    private final ToolInvoker toolInvoker;

    public AgentToolExecutor(ToolInvoker toolInvoker) {
        this.toolInvoker = toolInvoker;
    }

    public Object execute(LlmToolCall call, AgentExecutionPolicy policy, AgentExecutionContext context) throws IOException {
        if (context.traces().size() >= policy.maxToolCalls()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "maxToolCalls exceeded");
        }
        if (DESTRUCTIVE_TOOLS.contains(call.name()) && !policy.allowDestructiveTools()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Destructive tool blocked by policy: " + call.name());
        }
        Object result = toolInvoker.execute(call.name(), call.arguments());
        context.traces().add(new AgentToolCallTrace(call.name(), call.arguments(), result));
        context.toolResults().add(new LlmToolResult(call.name(), result));
        return result;
    }
}



