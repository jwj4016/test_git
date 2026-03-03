package com.example.opencode.file.dto;

import jakarta.validation.constraints.NotBlank;

public record WriteFileRequest(
        @NotBlank String path,
        String content,
        Boolean createParents
) {
}



