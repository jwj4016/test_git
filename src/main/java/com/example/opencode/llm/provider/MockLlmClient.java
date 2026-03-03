package com.example.opencode.llm.provider;

import com.example.opencode.llm.application.LlmClient;
import com.example.opencode.llm.domain.LlmToolCall;
import com.example.opencode.llm.domain.LlmToolResult;
import com.example.opencode.llm.domain.LlmTurnRequest;
import com.example.opencode.llm.domain.LlmTurnResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MockLlmClient implements LlmClient {
    private static final Pattern FILE_PATH_PATTERN = Pattern.compile("([\\w./-]+\\.[\\w-]+)");
    private static final Pattern QUOTED_PATTERN = Pattern.compile("\"([^\"]+)\"|'([^']+)'");

    @Override
    public String providerName() {
        return "mock";
    }

    @Override
    public LlmTurnResponse complete(LlmTurnRequest request) {
        List<LlmToolResult> toolResults = request.toolResults() == null ? List.of() : request.toolResults();
        String userMessage = request.userMessage() == null ? "" : request.userMessage();
        String lower = userMessage.toLowerCase(Locale.ROOT);

        if (!toolResults.isEmpty()) {
            return finalizeFromToolResults(toolResults);
        }

        if (looksLikeDelete(lower)) {
            String path = extractPath(userMessage);
            if (path == null) {
                return finalText(request, "Could not infer a file path. Provide an explicit path like notes/test.txt.");
            }
            boolean actualDelete = lower.contains("confirm") || lower.contains("actual delete") || lower.contains("?ㅼ젣 ??젣");
            Map<String, Object> args = new LinkedHashMap<>();
            args.put("path", path);
            args.put("dryRun", !actualDelete);
            if (actualDelete) {
                args.put("confirm", true);
            }
            return toolCalls(request, List.of(new LlmToolCall("delete_file", args)));
        }

        String path = extractPath(userMessage);
        boolean asksRead = looksLikeRead(lower);
        boolean asksSearch = looksLikeSearch(lower) || path == null;

        if (asksRead && path != null) {
            return toolCalls(request, List.of(new LlmToolCall("read_file", Map.of("path", path))));
        }

        if (asksSearch) {
            String query = extractQuery(userMessage);
            if (query == null || query.isBlank()) {
                return finalText(request, "Could not infer a search query. Use quotes, e.g. \"test\".");
            }
            List<LlmToolCall> calls = new ArrayList<>();
            calls.add(new LlmToolCall("search_files", Map.of("query", query, "maxResults", 10)));
            return toolCalls(request, calls);
        }

        return finalText(request, "No action taken. Try asking to search, read, write, replace, or delete a file.");
    }

    @SuppressWarnings("unchecked")
    private LlmTurnResponse finalizeFromToolResults(List<LlmToolResult> toolResults) {
        LlmToolResult last = toolResults.get(toolResults.size() - 1);
        if ("search_files".equals(last.name()) && last.result() instanceof Map<?, ?> resultMap) {
            Object itemsObj = resultMap.get("items");
            if (itemsObj instanceof List<?> items) {
                String firstFile = firstFilePath(items);
                if (firstFile != null) {
                    return new LlmTurnResponse("mock", "mock-planner", null,
                            List.of(new LlmToolCall("read_file", Map.of("path", firstFile))), false);
                }
            }
            return new LlmTurnResponse("mock", "mock-planner", "Search completed. No readable file match found.",
                    List.of(), true);
        }
        if ("read_file".equals(last.name())) {
            return new LlmTurnResponse("mock", "mock-planner", "Read file completed.", List.of(), true);
        }
        if ("delete_file".equals(last.name())) {
            return new LlmTurnResponse("mock", "mock-planner", "Delete step completed.", List.of(), true);
        }
        if ("write_file".equals(last.name()) || "replace_text".equals(last.name())) {
            return new LlmTurnResponse("mock", "mock-planner", "Write/replace step completed.", List.of(), true);
        }
        return new LlmTurnResponse("mock", "mock-planner", "Tool execution completed.", List.of(), true);
    }

    private String firstFilePath(List<?> items) {
        for (Object itemObj : items) {
            if (itemObj instanceof Map<?, ?> item) {
                Object type = item.get("type");
                Object path = item.get("path");
                if ("file".equals(type) && path instanceof String pathStr) {
                    return pathStr;
                }
            }
        }
        return null;
    }

    private LlmTurnResponse finalText(LlmTurnRequest request, String text) {
        return new LlmTurnResponse(providerName(), defaultModel(request.model()), text, List.of(), true);
    }

    private LlmTurnResponse toolCalls(LlmTurnRequest request, List<LlmToolCall> calls) {
        return new LlmTurnResponse(providerName(), defaultModel(request.model()), null, calls, false);
    }

    private String defaultModel(String requestedModel) {
        return (requestedModel == null || requestedModel.isBlank()) ? "mock-planner" : requestedModel;
    }

    private boolean looksLikeDelete(String lower) {
        return lower.contains("delete") || lower.contains("remove") || lower.contains("??젣");
    }

    private boolean looksLikeRead(String lower) {
        return lower.contains("read") || lower.contains("open");
    }

    private boolean looksLikeSearch(String lower) {
        return lower.contains("search") || lower.contains("find");
    }

    private String extractPath(String message) {
        Matcher matcher = FILE_PATH_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String extractQuery(String message) {
        Matcher quoted = QUOTED_PATTERN.matcher(message);
        if (quoted.find()) {
            return quoted.group(1) != null ? quoted.group(1) : quoted.group(2);
        }
        String path = extractPath(message);
        String normalized = path == null ? message : message.replace(path, " ");
        String[] tokens = normalized.trim().split("\\s+");
        for (int i = tokens.length - 1; i >= 0; i--) {
            String token = tokens[i].replaceAll("[^\\p{L}\\p{N}_-]", "");
            if (token.length() >= 2) {
                return token;
            }
        }
        return null;
    }
}



