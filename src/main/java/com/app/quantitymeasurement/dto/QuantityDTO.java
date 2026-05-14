package com.app.quantitymeasurement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

/**
 * DTO for receiving quantity measurement input from client
 */
public class QuantityDTO {

    @NotNull(message = "Value is required")
    private Double value;

    @NotEmpty(message = "Unit is required")
    private String unit;

    @NotEmpty(message = "Measurement type is required")
    private String measurementType;

    @NotEmpty(message = "Operation type is required")
    private String operationType;

    @NotNull(message = "Second value is required")
    private Double secondValue;

    @NotEmpty(message = "Second unit is required")
    private String secondUnit;

    @NotEmpty(message = "Second measurement type is required")
    private String secondMeasurementType;

    public QuantityDTO() {
    }

    public QuantityDTO(Double value, String unit, String measurementType, String operationType) {
        this.value = value;
        this.unit = unit;
        this.measurementType = measurementType;
        this.operationType = operationType;
    }

    public QuantityDTO(Double value, String unit, String measurementType, String operationType,
                       Double secondValue, String secondUnit, String secondMeasurementType) {
        this.value = value;
        this.unit = unit;
        this.measurementType = measurementType;
        this.operationType = operationType;
        this.secondValue = secondValue;
        this.secondUnit = secondUnit;
        this.secondMeasurementType = secondMeasurementType;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getMeasurementType() {
        return measurementType;
    }

    public void setMeasurementType(String measurementType) {
        this.measurementType = measurementType;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public Double getSecondValue() {
        return secondValue;
    }

    public void setSecondValue(Double secondValue) {
        this.secondValue = secondValue;
    }

    public String getSecondUnit() {
        return secondUnit;
    }

    public void setSecondUnit(String secondUnit) {
        this.secondUnit = secondUnit;
    }

    public String getSecondMeasurementType() {
        return secondMeasurementType;
    }

    public void setSecondMeasurementType(String secondMeasurementType) {
        this.secondMeasurementType = secondMeasurementType;
    }

    /**
     * Validates that the unit is valid for the given measurement type
     *
     * @return true if unit matches measurement type, false otherwise
     */
    public boolean isValidUnitForMeasurementType() {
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

    public boolean isValidSecondUnitForMeasurementType() {
        if (secondUnit == null || secondMeasurementType == null) {
            return false;
        }

        return switch (secondMeasurementType.toUpperCase()) {
            case "LENGTH" -> isValidLengthUnit(secondUnit);
            case "VOLUME" -> isValidVolumeUnit(secondUnit);
            case "WEIGHT" -> isValidWeightUnit(secondUnit);
            case "TEMPERATURE" -> isValidTemperatureUnit(secondUnit);
            default -> false;
        };
    }

    public boolean isValidUnitsForMeasurementTypes() {
        return isValidUnitForMeasurementType() && isValidSecondUnitForMeasurementType();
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
}
