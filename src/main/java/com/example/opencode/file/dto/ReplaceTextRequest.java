package com.example.opencode.file.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplaceTextRequest(
        @NotBlank String path,
        @NotBlank String targetText,
        String replacementText,
        Boolean replaceAll
) {
}



