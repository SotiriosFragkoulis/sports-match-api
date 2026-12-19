package com.sportsmatch.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record MatchResponse(

        Long id,
        String description,
        LocalDate matchDate,
        LocalTime matchTime,
        String teamA,
        String teamB,
        Integer sport

) {
}