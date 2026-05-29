package com.example.bookplanner.dto;

public record HistoryItemDto(
        Long taskId,
        Long bookId,
        String title,
        String posterUrl,
        String reviewNote
) {
}
