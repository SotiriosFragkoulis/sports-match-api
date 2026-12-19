package com.sportsmatch.api.repository;

import com.sportsmatch.api.entity.MatchOdds;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MatchOddsRepository
        extends JpaRepository<MatchOdds, Long> {

    List<MatchOdds> findAllByMatch_IdOrderByIdAsc(Long matchId);

    Optional<MatchOdds> findByIdAndMatch_Id(
            Long id, Long matchId);
}