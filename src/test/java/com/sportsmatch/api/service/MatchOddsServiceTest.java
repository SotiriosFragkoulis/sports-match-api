package com.sportsmatch.api.service;

import com.sportsmatch.api.dto.MatchOddsRequest;
import com.sportsmatch.api.dto.MatchOddsResponse;
import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.MatchOdds;
import com.sportsmatch.api.entity.Sport;
import com.sportsmatch.api.exception.ResourceNotFoundException;
import com.sportsmatch.api.repository.MatchOddsRepository;
import com.sportsmatch.api.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchOddsServiceTest {

    private static final Long MATCH_ID = 10L;
    private static final Long ODDS_ID = 25L;
    private static final Long WRONG_MATCH_ID = 11L;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchOddsRepository matchOddsRepository;

    @InjectMocks
    private MatchOddsService matchOddsService;

    @Test
    void shouldCreateOddsForExistingMatch() {
        Match match = createMatch();

        MatchOddsRequest request =
                new MatchOddsRequest("X", new BigDecimal("1.50"));

        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(match));

        when(matchOddsRepository.save(any(MatchOdds.class)))
                .thenAnswer(invocation -> {
                    MatchOdds odds = invocation.getArgument(0);
                    ReflectionTestUtils.setField(odds, "id", ODDS_ID);
                    return odds;
                });

        MatchOddsResponse response =
                matchOddsService.createMatchOdds(MATCH_ID, request);

        assertThat(response.id()).isEqualTo(ODDS_ID);
        assertThat(response.matchId()).isEqualTo(MATCH_ID);
        assertThat(response.specifier()).isEqualTo("X");
        assertThat(response.odd()).isEqualByComparingTo("1.50");

        ArgumentCaptor<MatchOdds> captor =
                ArgumentCaptor.forClass(MatchOdds.class);

        verify(matchOddsRepository).save(captor.capture());

        assertThat(captor.getValue().getMatch()).isSameAs(match);
    }

    @Test
    void shouldRejectCreationWhenParentDoesNotExist() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchOddsService.createMatchOdds(MATCH_ID, createRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Match not found with id: " + MATCH_ID);

        verifyNoInteractions(matchOddsRepository);
    }

    @Test
    void shouldReturnOddsForMatch() {
        Match match = createMatch();
        MatchOdds firstOdds = createOdds(match, ODDS_ID);
        MatchOdds secondOdds = createOdds(match, 26L);

        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(match));

        when(matchOddsRepository.findAllByMatch_IdOrderByIdAsc(MATCH_ID))
                .thenReturn(List.of(firstOdds, secondOdds));

        List<MatchOddsResponse> responses =
                matchOddsService.getAllMatchOdds(MATCH_ID);

        assertThat(responses)
                .extracting(MatchOddsResponse::id)
                .containsExactly(ODDS_ID, 26L);

        assertThat(responses)
                .allSatisfy(response ->
                        assertThat(response.matchId()).isEqualTo(MATCH_ID));
    }

    @Test
    void shouldReturnEmptyListWhenMatchHasNoOdds() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.of(createMatch()));

        when(matchOddsRepository.findAllByMatch_IdOrderByIdAsc(MATCH_ID))
                .thenReturn(List.of());

        assertThat(matchOddsService.getAllMatchOdds(MATCH_ID))
                .isEmpty();
    }

    @Test
    void shouldRejectListingWhenParentDoesNotExist() {
        when(matchRepository.findById(MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchOddsService.getAllMatchOdds(MATCH_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(matchOddsRepository);
    }

    @Test
    void shouldReturnOddsByIdAndMatchId() {
        MatchOdds odds = createOdds(createMatch(), ODDS_ID);

        when(matchOddsRepository.findByIdAndMatch_Id(ODDS_ID, MATCH_ID))
                .thenReturn(Optional.of(odds));

        MatchOddsResponse response =
                matchOddsService.getMatchOddsById(MATCH_ID, ODDS_ID);

        assertThat(response.id()).isEqualTo(ODDS_ID);
        assertThat(response.matchId()).isEqualTo(MATCH_ID);
        assertThat(response.specifier()).isEqualTo("X");
        assertThat(response.odd()).isEqualByComparingTo("1.50");
    }

    @Test
    void shouldRejectReadWhenOddsDoNotBelongToMatch() {
        when(matchOddsRepository.findByIdAndMatch_Id(
                ODDS_ID, WRONG_MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchOddsService.getMatchOddsById(WRONG_MATCH_ID, ODDS_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(
                        "Match odds not found with id: " + ODDS_ID
                                + " for match id: " + WRONG_MATCH_ID
                );
    }

    @Test
    void shouldUpdateOddsForMatch() {
        MatchOdds odds = createOdds(createMatch(), ODDS_ID);

        MatchOddsRequest request =
                new MatchOddsRequest("1", new BigDecimal("2.75"));

        when(matchOddsRepository.findByIdAndMatch_Id(ODDS_ID, MATCH_ID))
                .thenReturn(Optional.of(odds));

        MatchOddsResponse response =
                matchOddsService.updateMatchOdds(
                        MATCH_ID, ODDS_ID, request);

        assertThat(response.id()).isEqualTo(ODDS_ID);
        assertThat(response.matchId()).isEqualTo(MATCH_ID);
        assertThat(response.specifier()).isEqualTo("1");
        assertThat(response.odd()).isEqualByComparingTo("2.75");

        assertThat(odds.getSpecifier()).isEqualTo("1");
        assertThat(odds.getOdd()).isEqualByComparingTo("2.75");

        verify(matchOddsRepository, never()).save(any(MatchOdds.class));
    }

    @Test
    void shouldRejectUpdateWhenOddsDoNotBelongToMatch() {
        when(matchOddsRepository.findByIdAndMatch_Id(
                ODDS_ID, WRONG_MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchOddsService.updateMatchOdds(
                        WRONG_MATCH_ID, ODDS_ID, createRequest()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(matchOddsRepository, never()).save(any(MatchOdds.class));
    }

    @Test
    void shouldDeleteOddsForMatch() {
        MatchOdds odds = createOdds(createMatch(), ODDS_ID);

        when(matchOddsRepository.findByIdAndMatch_Id(ODDS_ID, MATCH_ID))
                .thenReturn(Optional.of(odds));

        matchOddsService.deleteMatchOdds(MATCH_ID, ODDS_ID);

        verify(matchOddsRepository).delete(odds);
    }

    @Test
    void shouldRejectDeleteWhenOddsDoNotBelongToMatch() {
        when(matchOddsRepository.findByIdAndMatch_Id(
                ODDS_ID, WRONG_MATCH_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                matchOddsService.deleteMatchOdds(WRONG_MATCH_ID, ODDS_ID))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(matchOddsRepository, never())
                .delete(any(MatchOdds.class));
    }

    private MatchOddsRequest createRequest() {
        return new MatchOddsRequest("X", new BigDecimal("1.50"));
    }

    private Match createMatch() {
        Match match = new Match(
                "OSFP-PAO",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(20, 30),
                "OSFP",
                "PAO",
                Sport.FOOTBALL
        );

        ReflectionTestUtils.setField(match, "id", MATCH_ID);

        return match;
    }

    private MatchOdds createOdds(Match match, Long id) {
        MatchOdds odds = new MatchOdds(
                match,
                "X",
                new BigDecimal("1.50")
        );

        ReflectionTestUtils.setField(odds, "id", id);

        return odds;
    }
}