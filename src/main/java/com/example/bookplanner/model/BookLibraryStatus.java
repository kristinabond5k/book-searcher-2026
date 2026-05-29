package com.example.bookplanner.model;

public enum BookLibraryStatus {
    WATCHED,
    PLANNED,
    IN_LIBRARY;

    public String labelUk() {
        return switch (this) {
            case PLANNED -> "Заплановано";
            case WATCHED -> "Переглянуто";
            case IN_LIBRARY -> "У колекції";
        };
    }
}
