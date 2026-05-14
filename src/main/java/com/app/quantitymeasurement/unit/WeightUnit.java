package com.app.quantitymeasurement.unit;

/**
 * Enum for weight/mass measurement units
 */
public enum WeightUnit {
    MILLIGRAM("mg"),
    GRAM("g"),
    KILOGRAM("kg"),
    POUND("lb"),
    OUNCE("oz"),
    TON("ton");

    private final String symbol;

    WeightUnit(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static WeightUnit fromString(String value) {
        for (WeightUnit unit : WeightUnit.values()) {
            if (unit.name().equalsIgnoreCase(value) || unit.symbol.equalsIgnoreCase(value)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("Invalid WeightUnit: " + value);
    }
}
