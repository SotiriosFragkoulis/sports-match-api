package com.sportsmatch.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MatchOddsRequest(

        @NotBlank
        @Size(max = 50)
        String specifier,

        @NotNull
        @DecimalMin(value = "1", inclusive = false)
        @Digits(integer = 8, fraction = 4)
        BigDecimal odd

) {
}