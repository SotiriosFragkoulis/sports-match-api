package com.sportsmatch.api.converter;

import com.sportsmatch.api.entity.Sport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class SportConverterTest {

    private final SportConverter converter = new SportConverter();

    @ParameterizedTest
    @CsvSource({
            "FOOTBALL, 1",
            "BASKETBALL, 2"
    })
    void shouldConvertSportInBothDirections(Sport sport, short code) {
        assertThat(converter.convertToDatabaseColumn(sport))
                .isEqualTo(code);

        assertThat(converter.convertToEntityAttribute(code))
                .isEqualTo(sport);
    }

    @Test
    void shouldHandleNullValues() {
        assertThat(converter.convertToDatabaseColumn(null))
                .isNull();

        assertThat(converter.convertToEntityAttribute(null))
                .isNull();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 3, -1})
    void shouldRejectUnsupportedSportCodes(int code) {
        assertThatThrownBy(() ->
                converter.convertToEntityAttribute((short) code))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unsupported sport code: " + code);
    }
}