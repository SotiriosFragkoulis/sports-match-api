package com.sportsmatch.api.mapper;

import com.sportsmatch.api.dto.MatchRequest;
import com.sportsmatch.api.dto.MatchResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.Sport;

public final class MatchMapper {

    private MatchMapper() {
    }

    public static Match toEntity(MatchRequest request) {
        return new Match(
                request.description(),
                request.matchDate(),
                request.matchTime(),
                request.teamA(),
                request.teamB(),
                Sport.fromCode(request.sport())
        );
    }

    public static MatchResponse toResponse(Match match) {
        return new MatchResponse(
                match.getId(),
                match.getDescription(),
                match.getMatchDate(),
                match.getMatchTime(),
                match.getTeamA(),
                match.getTeamB(),
                match.getSport().getCode()
        );
    }

    public static void updateEntity(
            Match match, MatchRequest request) {

        match.setDescription(request.description());
        match.setMatchDate(request.matchDate());
        match.setMatchTime(request.matchTime());
        match.setTeamA(request.teamA());
        match.setTeamB(request.teamB());
        match.setSport(Sport.fromCode(request.sport()));
    }
}