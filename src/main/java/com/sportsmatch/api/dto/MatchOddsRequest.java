package com.sportsmatch.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MatchOddsRequest(

        @NotBlank(message = "Specifier is required")
        @Size(max = 50, message = "Specifier must not exceed 50 characters")
        String specifier,

        @NotNull(message = "Odd is required")
        @DecimalMin(
                value = "1",
                inclusive = false,
                message = "Odd must be greater than 1"
        )
        @Digits(
                integer = 8,
                fraction = 4,
                message = "Odd must have at most 8 integer digits and 4 decimal places"
        )
        BigDecimal odd

) {
}