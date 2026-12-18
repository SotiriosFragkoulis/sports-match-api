package com.sportsmatch.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "match_odds")
public class MatchOdds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "match_id",
            nullable = false,
            updatable = false
    )
    private Match match;

    @Column(nullable = false, length = 50)
    private String specifier;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal odd;

    protected MatchOdds() {
    }

    public MatchOdds(Match match,
                     String specifier,
                     BigDecimal odd) {
        this.match = match;
        this.specifier = specifier;
        this.odd = odd;
    }

    public Long getId() {
        return id;
    }

    public Match getMatch() {
        return match;
    }

    public String getSpecifier() {
        return specifier;
    }

    public void setSpecifier(String specifier) {
        this.specifier = specifier;
    }

    public BigDecimal getOdd() {
        return odd;
    }

    public void setOdd(BigDecimal odd) {
        this.odd = odd;
    }
}