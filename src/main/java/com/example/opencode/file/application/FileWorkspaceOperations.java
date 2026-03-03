package com.example.opencode.file.application;

import com.example.opencode.file.dto.ReadFileRequest;
import com.example.opencode.file.dto.ReplaceTextRequest;
import com.example.opencode.file.dto.WriteFileRequest;

import java.io.IOException;
import java.util.Map;

public interface FileWorkspaceOperations {
    Map<String, Object> readFile(ReadFileRequest request) throws IOException;

    Map<String, Object> writeFile(WriteFileRequest request) throws IOException;

    Map<String, Object> replaceText(ReplaceTextRequest request) throws IOException;

    Map<String, Object> deleteFile(String path, boolean dryRun, boolean confirm) throws IOException;

    Map<String, Object> listFiles(String basePath, boolean recursive, int maxResults) throws IOException;

    Map<String, Object> searchFiles(String basePath, String query, int maxResults) throws IOException;
}
