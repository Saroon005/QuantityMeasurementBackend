package com.app.quantitymeasurement.unit;

/**
 * Enum for volume measurement units
 */
public enum VolumeUnit {
    MILLILITER("ml"),
    LITER("l"),
    GALLON("gal"),
    PINT("pt"),
    CUP("cup");

    private final String symbol;

    VolumeUnit(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static VolumeUnit fromString(String value) {
        for (VolumeUnit unit : VolumeUnit.values()) {
            if (unit.name().equalsIgnoreCase(value) || unit.symbol.equalsIgnoreCase(value)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("Invalid VolumeUnit: " + value);
    }
}
