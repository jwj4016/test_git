package com.example.opencode.llm.application;

import com.example.opencode.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LlmClientRouter {
    private final Map<String, LlmClient> clientsByProvider;

    public LlmClientRouter(List<LlmClient> clients) {
        this.clientsByProvider = clients.stream()
                .collect(Collectors.toMap(LlmClient::providerName, Function.identity()));
    }

    public LlmClient resolve(String provider) {
        String key = (provider == null || provider.isBlank()) ? "mock" : provider.trim().toLowerCase();
        LlmClient client = clientsByProvider.get(key);
        if (client == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported llm provider: " + key);
        }
        return client;
    }
}



