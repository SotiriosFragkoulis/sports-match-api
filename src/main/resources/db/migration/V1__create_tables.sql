CREATE TABLE matches (
                         id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         description VARCHAR(255) NOT NULL,
                         match_date DATE NOT NULL,
                         match_time TIME NOT NULL,
                         team_a VARCHAR(100) NOT NULL,
                         team_b VARCHAR(100) NOT NULL,
                         sport SMALLINT NOT NULL,

                         CONSTRAINT chk_matches_sport
                             CHECK (sport IN (1, 2))
);

CREATE TABLE match_odds (
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            match_id BIGINT NOT NULL,
                            specifier VARCHAR(50) NOT NULL,
                            odd NUMERIC(12, 4) NOT NULL,

                            CONSTRAINT fk_match_odds_match
                                FOREIGN KEY (match_id)
                                    REFERENCES matches (id)
                                    ON DELETE CASCADE,

                            CONSTRAINT chk_match_odds_odd
                                CHECK (odd > 1 AND odd <> 'NaN'::NUMERIC)
    );

CREATE INDEX idx_match_odds_match_id
    ON match_odds (match_id);