package com.sportsmatch.api.mapper;

import com.sportsmatch.api.dto.MatchOddsRequest;
import com.sportsmatch.api.dto.MatchOddsResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.MatchOdds;

public final class MatchOddsMapper {

    private MatchOddsMapper() {
    }

    public static MatchOdds toEntity(
            Match match, MatchOddsRequest request) {

        return new MatchOdds(
                match,
                request.specifier(),
                request.odd()
        );
    }

    public static MatchOddsResponse toResponse(MatchOdds odds) {
        return new MatchOddsResponse(
                odds.getId(),
                odds.getMatch().getId(),
                odds.getSpecifier(),
                odds.getOdd()
        );
    }

    public static void updateEntity(
            MatchOdds odds, MatchOddsRequest request) {

        odds.setSpecifier(request.specifier());
        odds.setOdd(request.odd());
    }
}