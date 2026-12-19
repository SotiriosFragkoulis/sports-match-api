package com.sportsmatch.api.service;

import com.sportsmatch.api.dto.MatchOddsRequest;
import com.sportsmatch.api.dto.MatchOddsResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.MatchOdds;
import com.sportsmatch.api.exception.ResourceNotFoundException;
import com.sportsmatch.api.mapper.MatchOddsMapper;
import com.sportsmatch.api.repository.MatchOddsRepository;
import com.sportsmatch.api.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchOddsService {

    private final MatchOddsRepository matchOddsRepository;
    private final MatchRepository matchRepository;

    public MatchOddsService(
            MatchOddsRepository matchOddsRepository,
            MatchRepository matchRepository) {

        this.matchOddsRepository = matchOddsRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional
    public MatchOddsResponse createMatchOdds(
            Long matchId, MatchOddsRequest request) {

        Match match = findMatchOrThrow(matchId);

        MatchOdds odds = MatchOddsMapper.toEntity(match, request);

        MatchOdds savedOdds = matchOddsRepository.save(odds);

        return MatchOddsMapper.toResponse(savedOdds);
    }

    @Transactional(readOnly = true)
    public List<MatchOddsResponse> getAllMatchOdds(Long matchId) {
        findMatchOrThrow(matchId);

        return matchOddsRepository
                .findAllByMatch_IdOrderByIdAsc(matchId)
                .stream()
                .map(MatchOddsMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchOddsResponse getMatchOddsById(
            Long matchId, Long id) {

        MatchOdds odds = findMatchOddsOrThrow(matchId, id);

        return MatchOddsMapper.toResponse(odds);
    }

    @Transactional
    public MatchOddsResponse updateMatchOdds(
            Long matchId, Long id, MatchOddsRequest request) {

        MatchOdds odds = findMatchOddsOrThrow(matchId, id);

        MatchOddsMapper.updateEntity(odds, request);

        return MatchOddsMapper.toResponse(odds);
    }

    @Transactional
    public void deleteMatchOdds(Long matchId, Long id) {
        MatchOdds odds = findMatchOddsOrThrow(matchId, id);

        matchOddsRepository.delete(odds);
    }

    private Match findMatchOrThrow(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found with id: " + matchId
                        )
                );
    }

    private MatchOdds findMatchOddsOrThrow(
            Long matchId, Long id) {

        return matchOddsRepository
                .findByIdAndMatch_Id(id, matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match odds not found with id: " + id
                                        + " for match id: " + matchId
                        )
                );
    }
}