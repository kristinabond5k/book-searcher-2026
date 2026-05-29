package com.example.bookplanner.dto;

public record PlannerItemDto(
        Long taskId,
        Long bookId,
        String title,
        String posterUrl,
        Integer totalPages,
        String reviewNote
) {
}
