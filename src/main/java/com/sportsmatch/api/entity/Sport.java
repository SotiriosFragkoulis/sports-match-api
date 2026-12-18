package com.sportsmatch.api.entity;

public enum Sport {

    FOOTBALL(1),
    BASKETBALL(2);

    private final int code;

    Sport(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static Sport fromCode(int code) {
        for (Sport sport : values()) {
            if (sport.getCode() == code) {
                return sport;
            }
        }

        throw new IllegalArgumentException(
                "Unsupported sport code: " + code);
    }
}