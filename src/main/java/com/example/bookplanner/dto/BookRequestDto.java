package com.example.bookplanner.dto;

import jakarta.validation.constraints.NotBlank;

public record BookRequestDto(
        @NotBlank String title,
        Integer releaseYear,
        String imdbId,
        String plotSummary,
        String posterUrl,
        Integer totalPages
) {
}
