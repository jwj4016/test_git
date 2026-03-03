package com.example.opencode.llm.provider;

import com.example.opencode.llm.application.LlmClient;
import com.example.opencode.llm.domain.LlmTurnRequest;
import com.example.opencode.llm.domain.LlmTurnResponse;
import com.example.opencode.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class OpenAiLlmClient implements LlmClient {
    @Override
    public String providerName() {
        return "openai";
    }

    @Override
    public LlmTurnResponse complete(LlmTurnRequest request) {
        throw new ApiException(
                HttpStatus.NOT_IMPLEMENTED,
                "openai provider skeleton only. Implement HTTP call in OpenAiLlmClient.complete() and configure API key."
        );
    }
}



