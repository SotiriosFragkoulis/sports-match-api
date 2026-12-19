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

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/odds")
public class MatchOddsController {

    private final MatchOddsService matchOddsService;

    public MatchOddsController(
            MatchOddsService matchOddsService) {

        this.matchOddsService = matchOddsService;
    }

    @PostMapping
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
    public ResponseEntity<List<MatchOddsResponse>> getAllMatchOdds(
            @PathVariable Long matchId) {

        return ResponseEntity.ok(
                matchOddsService.getAllMatchOdds(matchId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchOddsResponse> getMatchOddsById(
            @PathVariable Long matchId,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                matchOddsService.getMatchOddsById(matchId, id)
        );
    }

    @PutMapping("/{id}")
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
    public ResponseEntity<Void> deleteMatchOdds(
            @PathVariable Long matchId,
            @PathVariable Long id) {

        matchOddsService.deleteMatchOdds(matchId, id);

        return ResponseEntity.noContent().build();
    }
}