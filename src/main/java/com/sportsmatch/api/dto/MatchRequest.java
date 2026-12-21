package com.sportsmatch.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record MatchRequest(

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        @NotNull(message = "Match date is required")
        LocalDate matchDate,

        @NotNull(message = "Match time is required")
        LocalTime matchTime,

        @NotBlank(message = "Team A is required")
        @Size(max = 100, message = "Team A must not exceed 100 characters")
        String teamA,

        @NotBlank(message = "Team B is required")
        @Size(max = 100, message = "Team B must not exceed 100 characters")
        String teamB,

        @NotNull(message = "Sport is required")
        @Min(value = 1, message = "Sport must be 1 (Football) or 2 (Basketball)")
        @Max(value = 2, message = "Sport must be 1 (Football) or 2 (Basketball)")
        Integer sport

) {
}