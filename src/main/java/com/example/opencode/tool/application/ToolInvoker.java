package com.example.opencode.tool.application;

import java.io.IOException;
import java.util.Map;

public interface ToolInvoker {
    Object execute(String toolName, Map<String, Object> arguments) throws IOException;
}
