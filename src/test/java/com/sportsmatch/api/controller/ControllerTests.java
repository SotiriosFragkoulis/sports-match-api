package com.sportsmatch.api.controller;

import com.sportsmatch.api.config.JacksonConfig;
import com.sportsmatch.api.exception.ResourceNotFoundException;
import com.sportsmatch.api.service.MatchOddsService;
import com.sportsmatch.api.service.MatchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        MatchController.class,
        MatchOddsController.class
})
@Import(JacksonConfig.class)
class ControllerTests {

    private static final String MATCH_JSON = """
            {
                "description": "OSFP-PAO",
                "matchDate": "2026-12-20",
                "matchTime": "20:30:00",
                "teamA": "OSFP",
                "teamB": "PAO",
                "sport": %s
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchService matchService;

    @MockitoBean
    private MatchOddsService matchOddsService;

    @Test
    void shouldReturnFieldErrorsForInvalidMatch() throws Exception {
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "",
                                    "sport": 3
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail")
                        .value("Request validation failed."))
                .andExpect(jsonPath("$.errors[*].field",
                        hasItems("description", "sport", "teamA", "teamB")));

        verifyNoInteractions(matchService);
    }

    @Test
    void shouldReturnFieldErrorsForInvalidOdds() throws Exception {
        mockMvc.perform(post("/api/matches/10/odds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "specifier": "",
                                    "odd": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field",
                        hasItems("specifier", "odd")))
                .andExpect(jsonPath("$.errors[*].message",
                        hasItems(
                                "Specifier is required",
                                "Odd must be greater than 1"
                        )));

        verifyNoInteractions(matchOddsService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"1\"", "1.5", "3"})
    void shouldRejectInvalidSport(String sport) throws Exception {
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MATCH_JSON.formatted(sport)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(matchService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"specifier\":\"X\",\"odd\":\"2.50\"}",
            "{\"specifier\":1,\"odd\":2.50}",
            "{\"specifier\":\"X\",\"odd\":2.50,\"matchId\":20}",
            "{\"specifier\":\"X\",\"odd\":2.50",
            "{\"specifier\":\"X\",\"odd\":2.50} {}"
    })
    void shouldRejectInvalidOddsJson(String json) throws Exception {
        mockMvc.perform(post("/api/matches/10/odds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Malformed JSON or invalid field value."));

        verifyNoInteractions(matchOddsService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0.99",
            "1.00001",
            "100000000",
            "null"
    })
    void shouldRejectInvalidOddsValue(String odd) throws Exception {
        mockMvc.perform(post("/api/matches/10/odds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "specifier": "X",
                                "odd": %s
                            }
                            """.formatted(odd)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field",
                        hasItems("odd")));

        verifyNoInteractions(matchOddsService);
    }

    @Test
    void shouldRejectInvalidPathVariable() throws Exception {
        mockMvc.perform(get("/api/matches/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Invalid value for parameter: id"));

        verifyNoInteractions(matchService);
    }

    @Test
    void shouldReturnNotFoundForMissingMatch() throws Exception {
        when(matchService.getMatchById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Match not found with id: 999"));

        mockMvc.perform(get("/api/matches/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Match not found with id: 999"));
    }

    @Test
    void shouldRejectUnsupportedMethod() throws Exception {
        mockMvc.perform(patch("/api/matches/10"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void shouldRejectUnsupportedContentType() throws Exception {
        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Invalid body"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldHideUnexpectedExceptionDetails() throws Exception {
        when(matchService.getMatchById(10L))
                .thenThrow(new DataAccessResourceFailureException(
                        "Internal database connection details"));

        mockMvc.perform(get("/api/matches/10"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail")
                        .value("An unexpected error occurred."))
                .andExpect(content().string(
                        not(containsString("Internal database connection details"))
                ));
    }
}