package com.example.bookplanner.dto;

public record OpenLibrarySearchResultDto(
        String title,
        String year,
        String imdbId,
        String posterUrl
) {
}
