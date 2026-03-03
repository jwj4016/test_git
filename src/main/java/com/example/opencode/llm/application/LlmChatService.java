package com.example.opencode.llm.application;

import com.example.opencode.llm.domain.LlmTurnRequest;
import com.example.opencode.llm.domain.LlmTurnResponse;
import com.example.opencode.llm.dto.LlmChatRequestDto;
import com.example.opencode.llm.dto.LlmChatResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LlmChatService {
    private final LlmClientRouter llmClientRouter;

    public LlmChatService(LlmClientRouter llmClientRouter) {
        this.llmClientRouter = llmClientRouter;
    }

    public LlmChatResponseDto chat(LlmChatRequestDto request) {
        LlmClient client = llmClientRouter.resolve(request.provider());
        LlmTurnResponse response = client.complete(new LlmTurnRequest(
                client.providerName(),
                request.model(),
                request.systemPrompt(),
                request.message(),
                List.of(),
                List.of(),
                List.of()
        ));

        String text = response.text();
        if ((text == null || text.isBlank()) && response.toolCalls() != null && !response.toolCalls().isEmpty()) {
            text = "[tool_calls]" + response.toolCalls();
        }

        return new LlmChatResponseDto(response.provider(), response.model(), text);
    }
}
