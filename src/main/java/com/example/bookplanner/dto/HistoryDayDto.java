package com.example.bookplanner.dto;

import java.time.LocalDate;
import java.util.List;

public record HistoryDayDto(LocalDate date, List<HistoryItemDto> items) {
}
