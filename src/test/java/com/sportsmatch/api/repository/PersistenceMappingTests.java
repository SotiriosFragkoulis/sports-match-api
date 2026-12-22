package com.sportsmatch.api.repository;

import com.sportsmatch.api.entity.Match;
import com.sportsmatch.api.entity.MatchOdds;
import com.sportsmatch.api.entity.Sport;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import com.sportsmatch.api.config.TestcontainersConfiguration;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class PersistenceMappingTests {

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private MatchOddsRepository matchOddsRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldPersistMatchAndAssociatedOdds() {
        Match match = matchRepository.save(
                new Match(
                        "OSFP-PAO",
                        LocalDate.of(2026, 12, 18),
                        LocalTime.of(10, 0),
                        "OSFP",
                        "PAO",
                        Sport.FOOTBALL
                )
        );

        MatchOdds odds = matchOddsRepository.save(
                new MatchOdds(
                        match,
                        "X",
                        new BigDecimal("1.5000")
                )
        );

        entityManager.flush();
        entityManager.clear();

        Number storedSport = (Number) entityManager
                .createNativeQuery(
                        "SELECT sport FROM matches WHERE id = :id")
                .setParameter("id", match.getId())
                .getSingleResult();

        assertThat(storedSport.intValue()).isEqualTo(1);

        Match savedMatch = matchRepository
                .findById(match.getId())
                .orElseThrow();

        assertThat(savedMatch.getSport())
                .isEqualTo(Sport.FOOTBALL);

        MatchOdds savedOdds = matchOddsRepository
                .findByIdAndMatch_Id(odds.getId(), match.getId())
                .orElseThrow();

        assertThat(savedOdds.getSpecifier()).isEqualTo("X");

        assertThat(savedOdds.getOdd())
                .isEqualByComparingTo("1.5000");

        assertThat(matchOddsRepository
                .findAllByMatch_IdOrderByIdAsc(match.getId()))
                .extracting(MatchOdds::getId)
                .containsExactly(odds.getId());
    }
}