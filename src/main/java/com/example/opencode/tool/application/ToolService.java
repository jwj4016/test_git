package com.example.opencode.tool.application;

import com.example.opencode.file.application.FileWorkspaceOperations;
import com.example.opencode.file.dto.ReadFileRequest;
import com.example.opencode.file.dto.ReplaceTextRequest;
import com.example.opencode.file.dto.WriteFileRequest;
import com.example.opencode.shared.exception.ApiException;
import com.example.opencode.tool.dto.ToolDefinitionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class ToolService implements ToolCatalog, ToolInvoker {
    private final FileWorkspaceOperations fileOperations;

    public ToolService(FileWorkspaceOperations fileOperations) {
        this.fileOperations = fileOperations;
    }

    public List<ToolDefinitionResponse> listTools() {
        return List.of(
                new ToolDefinitionResponse(
                        "list_files",
                        "List files/directories under a workspace-relative directory.",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "path", Map.of(
                                                "type", "string",
                                                "description", "Base directory path. Defaults to ."
                                        ),
                                        "recursive", Map.of(
                                                "type", "boolean",
                                                "description", "Whether to walk subdirectories. Default false"
                                        ),
                                        "maxResults", Map.of(
                                                "type", "integer",
                                                "description", "Max entries to return (1-1000)"
                                        )
                                ),
                                "additionalProperties", false
                        )
                ),
                new ToolDefinitionResponse(
                        "search_files",
                        "Search files/directories by relative path substring or UTF-8 file content (case-insensitive).",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "query", Map.of(
                                                "type", "string",
                                                "description", "Substring to match in relative paths and file content"
                                        ),
                                        "path", Map.of(
                                                "type", "string",
                                                "description", "Base directory path. Defaults to ."
                                        ),
                                        "maxResults", Map.of(
                                                "type", "integer",
                                                "description", "Max entries to return (1-1000)"
                                        )
                                ),
                                "required", List.of("query"),
                                "additionalProperties", false
                        )
                ),
                new ToolDefinitionResponse(
                        "read_file",
                        "Read a UTF-8 text file inside the workspace.",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "path", Map.of(
                                                "type", "string",
                                                "description", "Workspace-relative file path"
                                        )
                                ),
                                "required", List.of("path"),
                                "additionalProperties", false
                        )
                ),
                new ToolDefinitionResponse(
                        "write_file",
                        "Write (create/overwrite) a UTF-8 text file inside the workspace.",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "path", Map.of(
                                                "type", "string",
                                                "description", "Workspace-relative file path"
                                        ),
                                        "content", Map.of(
                                                "type", "string",
                                                "description", "Full file content"
                                        ),
                                        "createParents", Map.of(
                                                "type", "boolean",
                                                "description", "Create parent directories if missing"
                                        )
                                ),
                                "required", List.of("path"),
                                "additionalProperties", false
                        )
                ),
                new ToolDefinitionResponse(
                        "replace_text",
                        "Replace text in a UTF-8 file.",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "path", Map.of("type", "string"),
                                        "targetText", Map.of("type", "string"),
                                        "replacementText", Map.of("type", "string"),
                                        "replaceAll", Map.of("type", "boolean")
                                ),
                                "required", List.of("path", "targetText"),
                                "additionalProperties", false
                        )
                ),
                new ToolDefinitionResponse(
                        "delete_file",
                        "Delete a file inside the workspace. Directory delete is not allowed. Supports dryRun preview.",
                        Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "path", Map.of(
                                                "type", "string",
                                                "description", "Workspace-relative file path"
                                        ),
                                        "confirm", Map.of(
                                                "type", "boolean",
                                                "description", "Must be true when dryRun=false"
                                        ),
                                        "dryRun", Map.of(
                                                "type", "boolean",
                                                "description", "If true, preview delete only (default true)"
                                        )
                                ),
                                "required", List.of("path"),
                                "additionalProperties", false
                        )
                )
        );
    }

    public Object execute(String toolName, Map<String, Object> arguments) throws IOException {
        if (toolName == null || toolName.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "toolName is required");
        }
        if (arguments == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "arguments is required");
        }

        switch (toolName) {
            case "list_files":
                return executeListFiles(arguments);
            case "search_files":
                return executeSearchFiles(arguments);
            case "read_file":
                return executeReadFile(arguments);
            case "write_file":
                return executeWriteFile(arguments);
            case "replace_text":
                return executeReplaceText(arguments);
            case "delete_file":
                return executeDeleteFile(arguments);
            default:
                throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown tool: " + toolName);
        }
    }

    private Object executeReadFile(Map<String, Object> arguments) throws IOException {
        String path = requireString(arguments, "path");
        return fileOperations.readFile(new ReadFileRequest(path));
    }

    private Object executeListFiles(Map<String, Object> arguments) throws IOException {
        String path = optionalString(arguments, "path");
        boolean recursive = optionalBoolean(arguments, "recursive", false);
        int maxResults = optionalInteger(arguments, "maxResults", 200);
        return fileOperations.listFiles(path, recursive, maxResults);
    }

    private Object executeSearchFiles(Map<String, Object> arguments) throws IOException {
        String query = requireString(arguments, "query");
        String path = optionalString(arguments, "path");
        int maxResults = optionalInteger(arguments, "maxResults", 50);
        return fileOperations.searchFiles(path, query, maxResults);
    }

    private Object executeWriteFile(Map<String, Object> arguments) throws IOException {
        String path = requireString(arguments, "path");
        String content = optionalString(arguments, "content");
        Boolean createParents = optionalBoxedBoolean(arguments, "createParents");
        return fileOperations.writeFile(new WriteFileRequest(path, content, createParents));
    }

    private Object executeReplaceText(Map<String, Object> arguments) throws IOException {
        String path = requireString(arguments, "path");
        String targetText = requireString(arguments, "targetText");
        String replacementText = optionalString(arguments, "replacementText");
        Boolean replaceAll = optionalBoxedBoolean(arguments, "replaceAll");
        return fileOperations.replaceText(new ReplaceTextRequest(path, targetText, replacementText, replaceAll));
    }

    private Object executeDeleteFile(Map<String, Object> arguments) throws IOException {
        String path = requireString(arguments, "path");
        boolean dryRun = optionalBoolean(arguments, "dryRun", true);
        boolean confirm = optionalBoolean(arguments, "confirm", false);
        return fileOperations.deleteFile(path, dryRun, confirm);
    }

    private String requireString(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (!(value instanceof String) || ((String) value).isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a non-empty string");
        }
        return (String) value;
    }

    private boolean requireBoolean(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (!(value instanceof Boolean)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a boolean");
        }
        return (Boolean) value;
    }

    private String optionalString(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a string");
        }
        return (String) value;
    }

    private boolean optionalBoolean(Map<String, Object> arguments, String key, boolean defaultValue) {
        Object value = arguments.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Boolean)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a boolean");
        }
        return (Boolean) value;
    }

    private Boolean optionalBoxedBoolean(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Boolean)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a boolean");
        }
        return (Boolean) value;
    }

    private int optionalInteger(Map<String, Object> arguments, String key, int defaultValue) {
        Object value = arguments.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, key + " must be a number");
    }
}



