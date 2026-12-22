package com.sportsmatch.api.integration;

import com.sportsmatch.api.config.TestcontainersConfiguration;
import com.sportsmatch.api.dto.MatchOddsResponse;
import com.sportsmatch.api.dto.MatchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SportsMatchApiIntegrationTests {

    private static final String MATCH_JSON = """
            {
                "description": "OSFP-PAO",
                "matchDate": "2026-12-20",
                "matchTime": "20:30:00",
                "teamA": "OSFP",
                "teamB": "PAO",
                "sport": 1
            }
            """;

    private static final String UPDATED_MATCH_JSON = """
            {
                "description": "OSFP-PAO Basketball",
                "matchDate": "2027-01-10",
                "matchTime": "19:00:00",
                "teamA": "OSFP",
                "teamB": "PAO",
                "sport": 2
            }
            """;

    private static final String ODDS_JSON = """
            {
                "specifier": "X",
                "odd": 1.50
            }
            """;

    private static final String UPDATED_ODDS_JSON = """
            {
                "specifier": "1",
                "odd": 2.75
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()", String.class);

        assertThat(databaseName).isEqualTo("sportsmatch_test");

        jdbcTemplate.update("DELETE FROM matches");
    }

    @Test
    void shouldCompleteMatchCrud() throws Exception {
        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        long matchId = createMatch();
        String path = matchPath(matchId);

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(matchId));

        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(matchId))
                .andExpect(jsonPath("$.description").value("OSFP-PAO"))
                .andExpect(jsonPath("$.sport").value(1));

        mockMvc.perform(put(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATED_MATCH_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sport").value(2));

        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description")
                        .value("OSFP-PAO Basketball"))
                .andExpect(jsonPath("$.sport").value(2));

        Integer storedSport = jdbcTemplate.queryForObject(
                "SELECT sport FROM matches WHERE id = ?",
                Integer.class,
                matchId
        );

        assertThat(storedSport).isEqualTo(2);

        mockMvc.perform(delete(path))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(path))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldCompleteOddsCrud() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(get(oddsPath(matchId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        long oddsId = createOdds(matchId);
        String path = oddsPath(matchId) + "/" + oddsId;

        mockMvc.perform(get(oddsPath(matchId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(oddsId))
                .andExpect(jsonPath("$.matchId").value(matchId))
                .andExpect(jsonPath("$.specifier").value("X"))
                .andExpect(jsonPath("$.odd").value(1.50));

        mockMvc.perform(put(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATED_ODDS_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specifier").value("1"))
                .andExpect(jsonPath("$.odd").value(2.75));

        mockMvc.perform(delete(path))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(path))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(matchPath(matchId)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectOddsBelongingToAnotherMatch() throws Exception {
        long firstMatchId = createMatch();
        long secondMatchId = createMatch();
        long oddsId = createOdds(firstMatchId);

        String wrongPath = oddsPath(secondMatchId) + "/" + oddsId;

        mockMvc.perform(get(wrongPath))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(wrongPath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATED_ODDS_JSON))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(wrongPath))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(oddsPath(firstMatchId) + "/" + oddsId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specifier").value("X"))
                .andExpect(jsonPath("$.odd").value(1.50));
    }

    @Test
    void shouldCascadeOddsWhenMatchDeleted() throws Exception {
        long firstMatchId = createMatch();
        long secondMatchId = createMatch();

        long firstOddsId = createOdds(firstMatchId);
        long duplicateOddsId = createOdds(firstMatchId);

        assertThat(firstOddsId).isNotEqualTo(duplicateOddsId);

        long secondMatchOddsId = createOdds(secondMatchId);

        mockMvc.perform(delete(matchPath(firstMatchId)))
                .andExpect(status().isNoContent());

        Long remainingOdds = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM match_odds WHERE match_id = ?",
                Long.class,
                firstMatchId
        );

        assertThat(remainingOdds).isZero();

        mockMvc.perform(get(oddsPath(firstMatchId)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(
                        oddsPath(secondMatchId) + "/" + secondMatchOddsId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectMissingParent() throws Exception {
        long missingMatchId = Long.MAX_VALUE;

        mockMvc.perform(get(oddsPath(missingMatchId)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post(oddsPath(missingMatchId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ODDS_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldEnforceDatabaseConstraints() throws Exception {
        long matchId = createMatch();

        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                INSERT INTO match_odds (match_id, specifier, odd)
                VALUES (?, ?, ?)
                """,
                matchId,
                "X",
                BigDecimal.ONE
        )).isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                INSERT INTO match_odds (match_id, specifier, odd)
                VALUES (?, ?, ?)
                """,
                -1L,
                "X",
                new BigDecimal("2.50")
        )).isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "UPDATE matches SET sport = 3 WHERE id = ?",
                matchId
        )).isInstanceOf(DataIntegrityViolationException.class);

        Long oddsCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM match_odds WHERE match_id = ?",
                Long.class,
                matchId
        );

        assertThat(oddsCount).isZero();
    }

    @Test
    void shouldExposeOpenApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title")
                        .value("Sports Match API"))
                .andExpect(jsonPath("$.paths['/api/matches'].get")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/matches'].post.responses['201']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/matches/{matchId}/odds'].post.responses['201']")
                        .exists());
    }

    private long createMatch() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MATCH_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        MatchResponse response = jsonMapper.readValue(
                result.getResponse().getContentAsByteArray(),
                MatchResponse.class
        );

        assertThat(response.id()).isNotNull();

        assertThat(result.getResponse().getHeader("Location"))
                .isEqualTo(matchPath(response.id()));

        return response.id();
    }

    private long createOdds(long matchId) throws Exception {
        MvcResult result = mockMvc.perform(post(oddsPath(matchId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ODDS_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        MatchOddsResponse response = jsonMapper.readValue(
                result.getResponse().getContentAsByteArray(),
                MatchOddsResponse.class
        );

        assertThat(response.id()).isNotNull();
        assertThat(response.matchId()).isEqualTo(matchId);

        assertThat(result.getResponse().getHeader("Location"))
                .isEqualTo(oddsPath(matchId) + "/" + response.id());

        return response.id();
    }

    private String matchPath(long matchId) {
        return "/api/matches/" + matchId;
    }

    private String oddsPath(long matchId) {
        return matchPath(matchId) + "/odds";
    }
}