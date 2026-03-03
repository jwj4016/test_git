package com.example.opencode.llm.application;

import com.example.opencode.llm.domain.LlmTurnRequest;
import com.example.opencode.llm.domain.LlmTurnResponse;

public interface LlmClient {
    String providerName();

    LlmTurnResponse complete(LlmTurnRequest request);
}
