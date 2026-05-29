package com.example.bookplanner.dto;

import com.example.bookplanner.model.BookLibraryStatus;

public record BookCardViewDto(
        Long id,
        String title,
        Integer releaseYear,
        String posterUrl,
        String plotSummary,
        Integer totalPages,
        BookLibraryStatus status
) {
    public boolean watched() {
        return status == BookLibraryStatus.WATCHED;
    }
}
