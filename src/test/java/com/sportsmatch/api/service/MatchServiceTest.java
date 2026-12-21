package com.sportsmatch.api.service;

import com.sportsmatch.api.dto.MatchRequest;
import com.sportsmatch.api.dto.MatchResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.Sport;
import com.sportsmatch.api.exception.ResourceNotFoundException;
import com.sportsmatch.api.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    private static final Long MATCH_ID = 10L;

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService matchService;

    @Test
    void shouldCreateMatch() {
        MatchRequest request = createRequest();

        when(matchRepository.save(any(Match.class)))
                .thenAnswer(invocation -> {
                    Match match = invocation.getArgument(0);
                    ReflectionTestUtils.setField(match, "id", MATCH_ID);
                    return match;
                });

        MatchResponse response = matchService.createMatch(request);

        assertThat(response).isEqualTo(new MatchResponse(
                MATCH_ID,
                "OSFP-PAO",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(20, 30),
                "OSFP",
                "PAO",
                1
        ));

        verify(matchRepository).save(any(Match.class));
    }

    @Test
    void shouldReturnAllMatchesSortedById() {
        when(matchRepository.findAll(Sort.by("id")))
                .thenReturn(List.of(
                        createMatch(10L),
                        createMatch(11L)
                ));

        List<MatchResponse> responses = matchService.getAllMatches();

        assertThat(responses)
                .extracting(MatchResponse::id)
                .containsExactly(10L, 11L);

        verify(matchRepository).findAll(Sort.by("id"));
    }

    @Test
    void shouldReturnEmptyListWhenNoMatchesExist() {
        when(matchRepository.findAll(Sort.by("id")))
                .thenReturn(List.of());

        List<MatchResponse> responses = matchService.getAllMatches();

        assertThat(responses).isEmpty();
    }

    @Test
    void shouldReturnMatchById() {
        Match match = createMatch(MATCH_ID);

        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(match));

        MatchResponse response = matchService.getMatchById(MATCH_ID);

        assertThat(response.id()).isEqualTo(MATCH_ID);
        assertThat(response.description()).isEqualTo("OSFP-PAO");
        assertThat(response.sport()).isEqualTo(1);
    }

    @Test
    void shouldThrowWhenMatchDoesNotExist() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.getMatchById(MATCH_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found with id: " + MATCH_ID);
    }

    @Test
    void shouldUpdateExistingMatch() {
        Match match = createMatch(MATCH_ID);

        MatchRequest request = new MatchRequest(
                "AEK-PAOK Basketball",
                LocalDate.of(2027, 1, 10),
                LocalTime.of(19, 0),
                "AEK",
                "PAOK",
                2
        );

        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(match));

        MatchResponse response =
                matchService.updateMatch(MATCH_ID, request);

        assertThat(response).isEqualTo(new MatchResponse(
                MATCH_ID,
                "AEK-PAOK Basketball",
                LocalDate.of(2027, 1, 10),
                LocalTime.of(19, 0),
                "AEK",
                "PAOK",
                2
        ));

        assertThat(match.getSport()).isEqualTo(Sport.BASKETBALL);
        assertThat(match.getDescription()).isEqualTo(request.description());

        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    void shouldRejectUpdateWhenMatchDoesNotExist() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchService.updateMatch(MATCH_ID, createRequest()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    void shouldDeleteExistingMatch() {
        Match match = createMatch(MATCH_ID);

        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(match));

        matchService.deleteMatch(MATCH_ID);

        verify(matchRepository).delete(match);
    }

    @Test
    void shouldRejectDeleteWhenMatchDoesNotExist() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.deleteMatch(MATCH_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(matchRepository, never()).delete(any(Match.class));
    }

    private MatchRequest createRequest() {
        return new MatchRequest(
                "OSFP-PAO",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(20, 30),
                "OSFP",
                "PAO",
                1
        );
    }

    private Match createMatch(Long id) {
        Match match = new Match(
                "OSFP-PAO",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(20, 30),
                "OSFP",
                "PAO",
                Sport.FOOTBALL
        );

        ReflectionTestUtils.setField(match, "id", id);

        return match;
    }
}