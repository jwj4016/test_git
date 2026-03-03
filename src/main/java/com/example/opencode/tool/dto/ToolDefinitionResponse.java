package com.example.opencode.tool.dto;

import java.util.Map;

public record ToolDefinitionResponse(
        String name,
        String description,
        Map<String, Object> inputSchema
) {
}



