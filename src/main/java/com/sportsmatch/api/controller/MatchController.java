package com.sportsmatch.api.controller;

import com.sportsmatch.api.dto.MatchRequest;
import com.sportsmatch.api.dto.MatchResponse;
import com.sportsmatch.api.service.MatchService;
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
@RequestMapping("/api/matches")
@Tag(
        name = "Matches",
        description = "Operations for managing sports matches"
)
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    @Operation(summary = "Create a match")
    @ApiResponse(
            responseCode = "201",
            description = "Match created successfully",
            useReturnTypeSchema = true,
            headers = @Header(
                    name = "Location",
                    description = "URI of the created match",
                    schema = @Schema(type = "string")
            )
    )
    public ResponseEntity<MatchResponse> createMatch(
            @Valid @RequestBody MatchRequest request) {

        MatchResponse response = matchService.createMatch(request);

        URI location = URI.create("/api/matches/" + response.id());

        return ResponseEntity.created(location)
                .body(response);
    }

    @GetMapping
    @Operation(summary = "Get all matches")
    public ResponseEntity<List<MatchResponse>> getAllMatches() {
        return ResponseEntity.ok(matchService.getAllMatches());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a match by ID")
    public ResponseEntity<MatchResponse> getMatchById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                matchService.getMatchById(id)
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a match")
    public ResponseEntity<MatchResponse> updateMatch(
            @PathVariable Long id,
            @Valid @RequestBody MatchRequest request) {

        return ResponseEntity.ok(
                matchService.updateMatch(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a match")
    @ApiResponse(
            responseCode = "204",
            description = "Match and its associated odds deleted successfully",
            content = @Content
    )
    public ResponseEntity<Void> deleteMatch(
            @PathVariable Long id) {

        matchService.deleteMatch(id);

        return ResponseEntity.noContent().build();
    }
}