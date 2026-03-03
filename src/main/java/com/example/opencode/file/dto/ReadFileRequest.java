package com.example.opencode.file.dto;

import jakarta.validation.constraints.NotBlank;

public record ReadFileRequest(
        @NotBlank String path
) {
}



