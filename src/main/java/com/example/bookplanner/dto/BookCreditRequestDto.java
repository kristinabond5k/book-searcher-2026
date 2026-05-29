package com.example.bookplanner.dto;

import com.example.bookplanner.model.CreditRole;
import jakarta.validation.constraints.NotNull;

public record BookCreditRequestDto(
        @NotNull Long personId,
        @NotNull CreditRole creditRole
) {
}
