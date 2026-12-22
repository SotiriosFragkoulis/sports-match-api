package com.sportsmatch.api.controller;

import com.sportsmatch.api.dto.MatchOddsRequest;
import com.sportsmatch.api.dto.MatchOddsResponse;
import com.sportsmatch.api.service.MatchOddsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/odds")
@Tag(
        name = "Match Odds",
        description = "Operations for managing odds associated with a match"
)
public class MatchOddsController {

    private final MatchOddsService matchOddsService;

    public MatchOddsController(
            MatchOddsService matchOddsService) {

        this.matchOddsService = matchOddsService;
    }

    @PostMapping
    @Operation(summary = "Create an odd for a match")
    @ApiResponse(
            responseCode = "201",
            description = "Match odd created successfully",
            useReturnTypeSchema = true,
            headers = @Header(
                    name = "Location",
                    description = "URI of the created match odd",
                    schema = @Schema(type = "string")
            )
    )
    public ResponseEntity<MatchOddsResponse> createMatchOdds(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchOddsRequest request) {

        MatchOddsResponse response =
                matchOddsService.createMatchOdds(matchId, request);

        URI location = URI.create(
                "/api/matches/" + matchId
                        + "/odds/" + response.id()
        );

        return ResponseEntity.created(location)
                .body(response);
    }

    @GetMapping
    @Operation(summary = "Get all odds for a match")
    public ResponseEntity<List<MatchOddsResponse>> getAllMatchOdds(
            @PathVariable Long matchId) {

        return ResponseEntity.ok(
                matchOddsService.getAllMatchOdds(matchId)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an odd by ID")
    public ResponseEntity<MatchOddsResponse> getMatchOddsById(
            @PathVariable Long matchId,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                matchOddsService.getMatchOddsById(matchId, id)
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a match odd")
    public ResponseEntity<MatchOddsResponse> updateMatchOdds(
            @PathVariable Long matchId,
            @PathVariable Long id,
            @Valid @RequestBody MatchOddsRequest request) {

        return ResponseEntity.ok(
                matchOddsService.updateMatchOdds(
                        matchId, id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a match odd")
    @ApiResponse(
            responseCode = "204",
            description = "Match odd deleted successfully",
            content = @Content
    )
    public ResponseEntity<Void> deleteMatchOdds(
            @PathVariable Long matchId,
            @PathVariable Long id) {

        matchOddsService.deleteMatchOdds(matchId, id);

        return ResponseEntity.noContent().build();
    }
}