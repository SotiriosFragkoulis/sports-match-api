package com.sportsmatch.api.converter;

import com.sportsmatch.api.entity.Sport;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SportConverter
        implements AttributeConverter<Sport, Short> {

    @Override
    public Short convertToDatabaseColumn(Sport sport) {
        return sport == null
                ? null
                : (short) sport.getCode();
    }

    @Override
    public Sport convertToEntityAttribute(Short code) {
        return code == null
                ? null
                : Sport.fromCode(code);
    }
}