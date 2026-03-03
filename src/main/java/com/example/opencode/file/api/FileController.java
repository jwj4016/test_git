package com.example.opencode.file.api;

import com.example.opencode.file.dto.ReadFileRequest;
import com.example.opencode.file.dto.ReplaceTextRequest;
import com.example.opencode.file.dto.WriteFileRequest;
import com.example.opencode.file.application.FileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/v1/file")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/read")
    public Map<String, Object> readFile(@Valid @RequestBody ReadFileRequest request) throws IOException {
        return fileService.readFile(request);
    }

    @PostMapping("/write")
    public Map<String, Object> writeFile(@Valid @RequestBody WriteFileRequest request) throws IOException {
        return fileService.writeFile(request);
    }

    @PostMapping("/replace")
    public Map<String, Object> replaceText(@Valid @RequestBody ReplaceTextRequest request) throws IOException {
        return fileService.replaceText(request);
    }
}



