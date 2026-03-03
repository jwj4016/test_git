package com.example.opencode.agent.planner;

import com.example.opencode.agent.application.AgentPlanner;
import com.example.opencode.llm.application.LlmClient;
import com.example.opencode.llm.application.LlmClientRouter;
import com.example.opencode.llm.domain.LlmTurnRequest;
import com.example.opencode.llm.domain.LlmTurnResponse;
import org.springframework.stereotype.Component;

@Component
public class LlmAgentPlanner implements AgentPlanner {
    private static final String DEFAULT_SYSTEM_PROMPT =
            "You are a file assistant. Use tools when needed. Prefer search_files before read_file when path is unknown. " +
            "Do not call delete_file unless the user clearly asks for deletion.";

    private final LlmClientRouter llmClientRouter;

    public LlmAgentPlanner(LlmClientRouter llmClientRouter) {
        this.llmClientRouter = llmClientRouter;
    }

    @Override
    public LlmTurnResponse planNext(AgentPlanInput input) {
        LlmClient client = llmClientRouter.resolve(input.provider());
        return client.complete(new LlmTurnRequest(
                client.providerName(),
                input.model(),
                DEFAULT_SYSTEM_PROMPT,
                input.userMessage(),
                input.context().conversation(),
                input.context().toolResults(),
                input.tools()
        ));
    }
}



