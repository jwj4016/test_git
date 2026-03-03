package com.example.opencode.agent.application;

import com.example.opencode.agent.domain.AgentExecutionContext;
import com.example.opencode.agent.domain.AgentExecutionPolicy;
import com.example.opencode.agent.support.AgentToolExecutor;
import com.example.opencode.agent.dto.AgentRunRequest;
import com.example.opencode.agent.dto.AgentRunResponse;
import com.example.opencode.llm.domain.LlmMessage;
import com.example.opencode.llm.domain.LlmToolCall;
import com.example.opencode.llm.domain.LlmTurnResponse;
import com.example.opencode.tool.application.ToolCatalog;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class AgentService {
    private final AgentPlanner agentPlanner;
    private final AgentToolExecutor agentToolExecutor;
    private final ToolCatalog toolCatalog;

    public AgentService(AgentPlanner agentPlanner, AgentToolExecutor agentToolExecutor, ToolCatalog toolCatalog) {
        this.agentPlanner = agentPlanner;
        this.agentToolExecutor = agentToolExecutor;
        this.toolCatalog = toolCatalog;
    }

    public AgentRunResponse run(AgentRunRequest request) throws IOException {
        AgentExecutionPolicy policy = new AgentExecutionPolicy(
                normalizeMaxToolCalls(request.maxToolCalls()),
                Boolean.TRUE.equals(request.allowDestructiveTools())
        );

        AgentExecutionContext context = new AgentExecutionContext();
        context.conversation().add(new LlmMessage("user", request.message()));

        String provider = request.llmProvider();
        String model = request.llmModel();
        String finalText = null;
        String mode = "llm-orchestrated";

        for (int i = 0; i <= policy.maxToolCalls(); i++) {
            LlmTurnResponse llmResponse = agentPlanner.planNext(new AgentPlanner.AgentPlanInput(
                    provider,
                    model,
                    request.message(),
                    toolCatalog.listTools(),
                    context
            ));

            provider = llmResponse.provider();
            model = llmResponse.model();

            if (llmResponse.finalAnswer() || llmResponse.toolCalls() == null || llmResponse.toolCalls().isEmpty()) {
                finalText = llmResponse.text() == null ? "Completed." : llmResponse.text();
                context.conversation().add(new LlmMessage("assistant", finalText));
                mode = "mock".equals(provider) ? "mock-planner" : "llm-orchestrated";
                break;
            }

            for (LlmToolCall call : llmResponse.toolCalls()) {
                Object result = agentToolExecutor.execute(call, policy, context);
                context.conversation().add(new LlmMessage(
                        "tool",
                        "tool=" + call.name() + ", result=" + summarizeResult(result)
                ));
            }
        }

        if (finalText == null) {
            finalText = "Stopped after reaching maxToolCalls.";
        }

        return new AgentRunResponse(
                mode,
                finalText,
                context.traces().size(),
                List.copyOf(context.traces())
        );
    }

    private int normalizeMaxToolCalls(Integer value) {
        if (value == null || value <= 0) {
            return 5;
        }
        return Math.min(value, 20);
    }

    private String summarizeResult(Object result) {
        String text = String.valueOf(result);
        if (text.length() > 400) {
            return text.substring(0, 400) + "...";
        }
        return text;
    }
}



