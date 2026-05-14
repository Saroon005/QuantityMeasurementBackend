package com.app.quantitymeasurement.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for input validation in quantity measurement requests
 * Enhanced version of QuantityDTO with additional validation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityInputDTO {

    @NotNull(message = "First value is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "First value must be greater than 0")
    private Double firstValue;

    @NotEmpty(message = "First unit is required")
    private String firstUnit;

    @NotEmpty(message = "First measurement type is required")
    private String firstMeasurementType;

    @DecimalMin(value = "0.0", inclusive = true, message = "Second value must be greater than or equal to 0")
    private Double secondValue;

    @NotEmpty(message = "Second unit is required")
    private String secondUnit;

    @NotEmpty(message = "Second measurement type is required")
    private String secondMeasurementType;

    @NotEmpty(message = "Operation type is required")
    @Pattern(regexp = "(?i)ADD|SUBTRACT|MULTIPLY|DIVIDE|COMPARE|CONVERT", message = "Operation must be one of: ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, CONVERT")
    private String operationType;

    /**
     * Validates that the units are valid for their respective measurement types
     *
     * @return true if both units match their measurement types, false otherwise
     */
    public boolean isValidForMeasurementTypes() {
        return isValidUnitForMeasurementType(firstUnit, firstMeasurementType)
                && isValidUnitForMeasurementType(secondUnit, secondMeasurementType);
    }

    private boolean isValidUnitForMeasurementType(String unit, String measurementType) {
        if (unit == null || measurementType == null) {
            return false;
        }

        return switch (measurementType.toUpperCase()) {
            case "LENGTH" -> isValidLengthUnit(unit);
            case "VOLUME" -> isValidVolumeUnit(unit);
            case "WEIGHT" -> isValidWeightUnit(unit);
            case "TEMPERATURE" -> isValidTemperatureUnit(unit);
            default -> false;
        };
    }

    private boolean isValidLengthUnit(String unit) {
        return unit.matches("(?i)(MILLIMETER|mm|CENTIMETER|cm|METER|m|KILOMETER|km|INCH|in|FOOT|ft|YARD|yd|MILE|mi)");
    }

    private boolean isValidVolumeUnit(String unit) {
        return unit.matches("(?i)(MILLILITER|ml|LITER|l|GALLON|gal|PINT|pt|CUP|cup)");
    }

    private boolean isValidWeightUnit(String unit) {
        return unit.matches("(?i)(MILLIGRAM|mg|GRAM|g|KILOGRAM|kg|POUND|lb|OUNCE|oz|TON|ton)");
    }

    private boolean isValidTemperatureUnit(String unit) {
        return unit.matches("(?i)(CELSIUS|°C|FAHRENHEIT|°F|KELVIN|K)");
    }

    /**
     * Get operation type in uppercase for consistency
     */
    public String getOperationTypeUpperCase() {
        return operationType != null ? operationType.toUpperCase() : null;
    }
}
