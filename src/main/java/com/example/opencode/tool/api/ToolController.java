package com.example.opencode.tool.api;

import com.example.opencode.tool.dto.ToolDefinitionResponse;
import com.example.opencode.tool.dto.ToolExecuteRequest;
import com.example.opencode.tool.dto.ToolExecuteResponse;
import com.example.opencode.tool.application.ToolService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/v1/tools")
public class ToolController {
    private final ToolService toolService;

    public ToolController(ToolService toolService) {
        this.toolService = toolService;
    }

    @GetMapping
    public List<ToolDefinitionResponse> listTools() {
        return toolService.listTools();
    }

    @PostMapping("/execute")
    public ToolExecuteResponse execute(@Valid @RequestBody ToolExecuteRequest request) throws IOException {
        Object result = toolService.execute(request.toolName(), request.arguments());
        return new ToolExecuteResponse(request.toolName(), result);
    }
}



