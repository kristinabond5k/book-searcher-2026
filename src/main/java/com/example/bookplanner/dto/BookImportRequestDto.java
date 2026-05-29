package com.example.bookplanner.dto;

import jakarta.validation.constraints.NotBlank;

public record BookImportRequestDto(@NotBlank String imdbId) {
}
