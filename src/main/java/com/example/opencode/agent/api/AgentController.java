package com.example.opencode.agent.api;

import com.example.opencode.agent.dto.AgentRunRequest;
import com.example.opencode.agent.dto.AgentRunResponse;
import com.example.opencode.agent.application.AgentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/v1/agent")
public class AgentController {
    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/run")
    public AgentRunResponse run(@Valid @RequestBody AgentRunRequest request) throws IOException {
        return agentService.run(request);
    }
}



