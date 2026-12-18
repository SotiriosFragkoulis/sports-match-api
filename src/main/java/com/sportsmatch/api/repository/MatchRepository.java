package com.sportsmatch.api.repository;

import com.sportsmatch.api.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository
        extends JpaRepository<Match, Long> {
}