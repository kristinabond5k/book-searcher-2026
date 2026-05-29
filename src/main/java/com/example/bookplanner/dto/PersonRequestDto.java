package com.example.bookplanner.dto;

import jakarta.validation.constraints.NotBlank;

public record PersonRequestDto(@NotBlank String name) {
}
