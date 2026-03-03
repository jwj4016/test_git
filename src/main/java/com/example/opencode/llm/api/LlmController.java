package com.example.opencode.llm.api;

import com.example.opencode.llm.dto.LlmChatRequestDto;
import com.example.opencode.llm.dto.LlmChatResponseDto;
import com.example.opencode.llm.application.LlmChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/llm")
public class LlmController {
    private final LlmChatService llmChatService;

    public LlmController(LlmChatService llmChatService) {
        this.llmChatService = llmChatService;
    }

    @PostMapping("/chat")
    public LlmChatResponseDto chat(@Valid @RequestBody LlmChatRequestDto request) {
        return llmChatService.chat(request);
    }
}



