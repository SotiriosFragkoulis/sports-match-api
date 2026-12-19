package com.sportsmatch.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record MatchRequest(

        @NotBlank
        @Size(max = 255)
        String description,

        @NotNull
        LocalDate matchDate,

        @NotNull
        LocalTime matchTime,

        @NotBlank
        @Size(max = 100)
        String teamA,

        @NotBlank
        @Size(max = 100)
        String teamB,

        @NotNull
        @Min(1)
        @Max(2)
        Integer sport

) {
}