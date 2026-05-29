package com.example.bookplanner.dto;

import com.example.bookplanner.model.WatchTaskStatus;

import java.time.LocalDate;

public record WatchTaskResponseDto(
        Long id,
        Long bookId,
        String bookTitle,
        LocalDate plannedDate,
        LocalDate completedDate,
        WatchTaskStatus status,
        String companionNote,
        String reviewNote
) {
}
