package com.example.bookplanner.dto;

public record BookResponseDto(
        Long id,
        String title,
        Integer releaseYear,
        String imdbId,
        String plotSummary,
        String posterUrl,
        Integer totalPages
) {
}
