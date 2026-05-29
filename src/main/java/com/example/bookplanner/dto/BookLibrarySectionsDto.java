package com.example.bookplanner.dto;

import java.util.List;

public record BookLibrarySectionsDto(
        List<BookCardViewDto> planned,
        List<BookCardViewDto> watched,
        List<BookCardViewDto> inLibrary
) {
}
