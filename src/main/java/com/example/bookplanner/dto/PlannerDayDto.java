package com.example.bookplanner.dto;

import java.time.LocalDate;
import java.util.List;

public record PlannerDayDto(LocalDate date, List<PlannerItemDto> items) {
}
