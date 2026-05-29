package com.example.bookplanner.dto;

import com.example.bookplanner.model.CreditRole;

public record BookCreditResponseDto(
        Long id,
        Long personId,
        String personName,
        CreditRole creditRole
) {
}
