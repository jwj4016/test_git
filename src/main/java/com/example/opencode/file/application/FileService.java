package com.example.opencode.file.application;

import com.example.opencode.shared.config.AppProperties;
import com.example.opencode.file.dto.ReadFileRequest;
import com.example.opencode.file.dto.ReplaceTextRequest;
import com.example.opencode.file.dto.WriteFileRequest;
import com.example.opencode.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class FileService implements FileWorkspaceOperations {
    private final AppProperties appProperties;

    public FileService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public Map<String, Object> readFile(ReadFileRequest request) throws IOException {
        Path target = resolveSafe(request.path());
        if (!Files.exists(target)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found");
        }
        if (Files.isDirectory(target)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Path is a directory");
        }

        String content = Files.readString(target, StandardCharsets.UTF_8);
        return Map.of(
                "path", relativize(target),
                "content", content,
                "size", content.length()
        );
    }

    public Map<String, Object> writeFile(WriteFileRequest request) throws IOException {
        Path target = resolveSafe(request.path());
        String content = request.content() == null ? "" : request.content();

        Path parent = target.getParent();
        if (parent != null && !Files.exists(parent)) {
            if (Boolean.TRUE.equals(request.createParents())) {
                Files.createDirectories(parent);
            } else {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Parent directory does not exist");
            }
        }

        Files.writeString(
                target,
                content,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );

        return Map.of(
                "path", relativize(target),
                "written", true,
                "size", content.length()
        );
    }

    public Map<String, Object> replaceText(ReplaceTextRequest request) throws IOException {
        Path target = resolveSafe(request.path());
        if (!Files.exists(target) || Files.isDirectory(target)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found");
        }

        String original = Files.readString(target, StandardCharsets.UTF_8);
        String replacementText = request.replacementText() == null ? "" : request.replacementText();
        boolean replaceAll = Boolean.TRUE.equals(request.replaceAll());

        String updated;
        int replacements;
        if (replaceAll) {
            replacements = countOccurrences(original, request.targetText());
            updated = original.replace(request.targetText(), replacementText);
        } else {
            int index = original.indexOf(request.targetText());
            if (index < 0) {
                replacements = 0;
                updated = original;
            } else {
                replacements = 1;
                updated = original.substring(0, index)
                        + replacementText
                        + original.substring(index + request.targetText().length());
            }
        }

        if (replacements == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "targetText not found");
        }

        Files.writeString(
                target,
                updated,
                StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );

        Map<String, Object> response = new HashMap<>();
        response.put("path", relativize(target));
        response.put("replacements", replacements);
        response.put("size", updated.length());
        return response;
    }

    public Map<String, Object> deleteFile(String path, boolean confirm) throws IOException {
        return deleteFile(path, false, confirm);
    }

    public Map<String, Object> deleteFile(String path, boolean dryRun, boolean confirm) throws IOException {
        Path target = resolveSafe(path);
        if (!Files.exists(target)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "File not found");
        }
        if (Files.isDirectory(target)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Directory delete is not allowed");
        }

        long size = Files.size(target);
        if (dryRun) {
            return Map.of(
                    "path", relativize(target),
                    "wouldDelete", true,
                    "deleted", false,
                    "size", size,
                    "requiresConfirm", true
            );
        }

        if (!confirm) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "confirm=true is required when dryRun=false");
        }

        Files.delete(target);

        return Map.of(
                "path", relativize(target),
                "deleted", true,
                "size", size
        );
    }

    public Map<String, Object> listFiles(String basePath, boolean recursive, int maxResults) throws IOException {
        Path base = resolveSafe(basePath == null || basePath.isBlank() ? "." : basePath);
        if (!Files.exists(base)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Base path not found");
        }
        if (!Files.isDirectory(base)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Base path must be a directory");
        }

        int safeMax = normalizeMaxResults(maxResults, 200);
        List<Map<String, Object>> items = new ArrayList<>();

        try (Stream<Path> stream = recursive ? Files.walk(base) : Files.list(base)) {
            stream.filter(path -> !path.equals(base))
                    .limit(safeMax)
                    .forEach(path -> items.add(toEntry(path)));
        }

        return Map.of(
                "basePath", relativize(base),
                "recursive", recursive,
                "count", items.size(),
                "items", items
        );
    }

    public Map<String, Object> searchFiles(String basePath, String query, int maxResults) throws IOException {
        if (query == null || query.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "query is required");
        }

        Path base = resolveSafe(basePath == null || basePath.isBlank() ? "." : basePath);
        if (!Files.exists(base)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Base path not found");
        }
        if (!Files.isDirectory(base)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Base path must be a directory");
        }

        int safeMax = normalizeMaxResults(maxResults, 50);
        String needle = query.toLowerCase();
        List<Map<String, Object>> items = new ArrayList<>();

        try (Stream<Path> stream = Files.walk(base)) {
            stream.filter(path -> !path.equals(base))
                    .filter(path -> matchesSearch(path, needle))
                    .limit(safeMax)
                    .forEach(path -> items.add(toSearchEntry(path, needle)));
        }

        return Map.of(
                "basePath", relativize(base),
                "query", query,
                "searches", List.of("path", "file_content"),
                "count", items.size(),
                "items", items
        );
    }

    private Path resolveSafe(String requestedPath) {
        if (requestedPath == null || requestedPath.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "path is required");
        }
        Path workspaceRoot = appProperties.getNormalizedWorkspaceRootPath();
        Path resolved = workspaceRoot.resolve(requestedPath).normalize();
        if (!resolved.startsWith(workspaceRoot)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access outside workspace is not allowed");
        }
        return resolved;
    }

    private String relativize(Path target) {
        return appProperties.getNormalizedWorkspaceRootPath().relativize(target).toString();
    }

    private Map<String, Object> toEntry(Path path) {
        try {
            boolean directory = Files.isDirectory(path);
            Map<String, Object> item = new HashMap<>();
            item.put("path", relativize(path));
            item.put("type", directory ? "directory" : "file");
            if (!directory) {
                item.put("size", Files.size(path));
            }
            return item;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to inspect path: " + path);
        }
    }

    private Map<String, Object> toSearchEntry(Path path, String needle) {
        Map<String, Object> item = toEntry(path);
        String relativePath = String.valueOf(item.get("path"));
        boolean pathMatch = relativePath.toLowerCase().contains(needle);
        item.put("pathMatch", pathMatch);

        if (!Files.isDirectory(path)) {
            boolean contentMatch = isTextContentMatch(path, needle);
            item.put("contentMatch", contentMatch);
        }
        return item;
    }

    private boolean matchesSearch(Path path, String needle) {
        String relativePath = relativize(path).toLowerCase();
        if (relativePath.contains(needle)) {
            return true;
        }
        return !Files.isDirectory(path) && isTextContentMatch(path, needle);
    }

    private boolean isTextContentMatch(Path path, String needle) {
        try {
            long size = Files.size(path);
            if (size > 1024 * 1024) {
                return false;
            }
            String content = Files.readString(path, StandardCharsets.UTF_8);
            return content.toLowerCase().contains(needle);
        } catch (Exception e) {
            return false;
        }
    }

    private int normalizeMaxResults(int requested, int defaultValue) {
        if (requested <= 0) {
            return defaultValue;
        }
        return Math.min(requested, 1000);
    }

    private int countOccurrences(String content, String target) {
        int count = 0;
        int index = 0;
        while ((index = content.indexOf(target, index)) >= 0) {
            count++;
            index += target.length();
        }
        return count;
    }
}



