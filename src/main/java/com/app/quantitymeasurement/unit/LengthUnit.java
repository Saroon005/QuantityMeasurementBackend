package com.app.quantitymeasurement.unit;

/**
 * Enum for length/distance measurement units
 */
public enum LengthUnit {
    MILLIMETER("mm"),
    CENTIMETER("cm"),
    METER("m"),
    KILOMETER("km"),
    INCH("in"),
    FOOT("ft"),
    YARD("yd"),
    MILE("mi");

    private final String symbol;

    LengthUnit(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static LengthUnit fromString(String value) {
        for (LengthUnit unit : LengthUnit.values()) {
            if (unit.name().equalsIgnoreCase(value) || unit.symbol.equalsIgnoreCase(value)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("Invalid LengthUnit: " + value);
    }
}
