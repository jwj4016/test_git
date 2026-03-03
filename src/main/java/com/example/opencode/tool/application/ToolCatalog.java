package com.example.opencode.tool.application;

import com.example.opencode.tool.dto.ToolDefinitionResponse;

import java.util.List;

public interface ToolCatalog {
    List<ToolDefinitionResponse> listTools();
}
