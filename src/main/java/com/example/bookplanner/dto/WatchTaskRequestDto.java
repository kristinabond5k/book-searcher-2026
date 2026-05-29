package com.example.bookplanner.dto;

import com.example.bookplanner.model.WatchTaskStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record WatchTaskRequestDto(
        @NotNull Long bookId,
        LocalDate plannedDate,
        WatchTaskStatus status,
        String companionNote,
        String reviewNote,
        LocalDate completedDate
) {
}
