package com.sportsmatch.api.service;

import com.sportsmatch.api.dto.MatchRequest;
import com.sportsmatch.api.dto.MatchResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.exception.ResourceNotFoundException;
import com.sportsmatch.api.mapper.MatchMapper;
import com.sportsmatch.api.repository.MatchRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    @Transactional
    public MatchResponse createMatch(MatchRequest request) {
        Match match = MatchMapper.toEntity(request);

        Match savedMatch = matchRepository.save(match);

        return MatchMapper.toResponse(savedMatch);
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> getAllMatches() {
        return matchRepository.findAll(Sort.by("id"))
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchResponse getMatchById(Long id) {
        Match match = findMatchOrThrow(id);

        return MatchMapper.toResponse(match);
    }

    @Transactional
    public MatchResponse updateMatch(
            Long id, MatchRequest request) {

        Match match = findMatchOrThrow(id);

        MatchMapper.updateEntity(match, request);

        return MatchMapper.toResponse(match);
    }

    @Transactional
    public void deleteMatch(Long id) {
        Match match = findMatchOrThrow(id);

        matchRepository.delete(match);
    }

    private Match findMatchOrThrow(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found with id: " + id
                        )
                );
    }
}