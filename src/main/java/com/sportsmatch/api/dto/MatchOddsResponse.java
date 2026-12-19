package com.sportsmatch.api.dto;

import java.math.BigDecimal;

public record MatchOddsResponse(

        Long id,
        Long matchId,
        String specifier,
        BigDecimal odd

) {
}