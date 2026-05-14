package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.dto.QuantityDTO;
import com.app.quantitymeasurement.dto.QuantityMeasurementDTO;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Service implementation for quantity measurement operations
 * Implements business logic for all quantity operations
 */
@Service
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private final QuantityMeasurementRepository repository;

    @Autowired
    public QuantityMeasurementServiceImpl(QuantityMeasurementRepository repository) {
        this.repository = repository;
    }

    @Override
    public QuantityMeasurementDTO performOperation(QuantityDTO dto) {
        if (!dto.isValidUnitsForMeasurementTypes()) {
            throw new QuantityMeasurementException(
                    "Invalid unit for measurement type",
                    "INVALID_UNIT",
                    "One or more units are not valid for their measurement types"
            );
        }

        String operation = dto.getOperationType().toUpperCase(Locale.ROOT);
        String firstType = dto.getMeasurementType().toUpperCase(Locale.ROOT);
        String secondType = dto.getSecondMeasurementType().toUpperCase(Locale.ROOT);

        if (!"CONVERT".equals(operation) && !firstType.equals(secondType)) {
            throw new QuantityMeasurementException(
                    "Measurement types must match for this operation",
                    "MEASUREMENT_TYPE_MISMATCH"
            );
        }

        double leftValue = dto.getValue();
        double rightValue = dto.getSecondValue();
        String leftUnit = dto.getUnit();
        String rightUnit = dto.getSecondUnit();

        double normalizedRight = rightValue;
        if (!leftUnit.equalsIgnoreCase(rightUnit) && !"CONVERT".equals(operation)) {
            normalizedRight = convertValue(rightValue, rightUnit, leftUnit, firstType);
        }

        double resultValue;
        String resultUnit;
        String resultMeasurementType;
        String resultString;

        switch (operation) {
            case "ADD" -> {
                resultValue = leftValue + normalizedRight;
                resultUnit = leftUnit;
                resultMeasurementType = firstType;
                resultString = leftValue + " " + leftUnit + " + " + rightValue + " " + rightUnit + " = " + resultValue + " " + resultUnit;
            }
            case "SUBTRACT" -> {
                resultValue = leftValue - normalizedRight;
                resultUnit = leftUnit;
                resultMeasurementType = firstType;
                resultString = leftValue + " " + leftUnit + " - " + rightValue + " " + rightUnit + " = " + resultValue + " " + resultUnit;
            }
            case "MULTIPLY" -> {
                resultValue = leftValue * normalizedRight;
                resultUnit = leftUnit;
                resultMeasurementType = firstType;
                resultString = leftValue + " * " + rightValue + " = " + resultValue + " " + resultUnit;
            }
            case "DIVIDE" -> {
                if (normalizedRight == 0) {
                    throw new QuantityMeasurementException("Cannot divide by zero", "DIVIDE_BY_ZERO");
                }
                resultValue = leftValue / normalizedRight;
                resultUnit = leftUnit;
                resultMeasurementType = firstType;
                resultString = leftValue + " / " + rightValue + " = " + resultValue + " " + resultUnit;
            }
            case "COMPARE" -> {
                int compare = Double.compare(leftValue, normalizedRight);
                resultValue = compare;
                resultUnit = "N/A";
                resultMeasurementType = firstType;
                String relation = compare == 0 ? "equal to" : (compare > 0 ? "greater than" : "less than");
                resultString = leftValue + " " + leftUnit + " is " + relation + " " + rightValue + " " + rightUnit;
            }
            case "CONVERT" -> {
                resultValue = convertValue(leftValue, leftUnit, rightUnit, firstType);
                resultUnit = rightUnit;
                resultMeasurementType = firstType;
                resultString = leftValue + " " + leftUnit + " = " + resultValue + " " + rightUnit;
            }
            default -> throw new QuantityMeasurementException("Unsupported operation type", "INVALID_OPERATION");
        }

        QuantityMeasurementEntity entity = new QuantityMeasurementEntity();
        entity.setThisValue(leftValue);
        entity.setThisUnit(leftUnit);
        entity.setThisMeasurementType(firstType);
        entity.setThatValue(rightValue);
        entity.setThatUnit(rightUnit);
        entity.setThatMeasurementType(secondType);
        entity.setOperation(operation);
        entity.setResultValue(resultValue);
        entity.setResultUnit(resultUnit);
        entity.setResultMeasurementType(resultMeasurementType);
        entity.setResultString(resultString);
        entity.setError(false);
        entity.setErrorMessage(null);

        QuantityMeasurementEntity savedEntity = repository.save(entity);
        return QuantityMeasurementDTO.fromEntity(savedEntity);
    }

    private double convertValue(double value, String fromUnit, String toUnit, String measurementType) {
        if (fromUnit.equalsIgnoreCase(toUnit)) {
            return value;
        }

        return switch (measurementType.toUpperCase(Locale.ROOT)) {
            case "LENGTH" -> convertLength(value, fromUnit, toUnit);
            case "VOLUME" -> convertVolume(value, fromUnit, toUnit);
            case "WEIGHT" -> convertWeight(value, fromUnit, toUnit);
            case "TEMPERATURE" -> convertTemperature(value, fromUnit, toUnit);
            default -> throw new QuantityMeasurementException("Unsupported measurement type", "INVALID_MEASUREMENT_TYPE");
        };
    }

    private double convertLength(double value, String from, String to) {
        double meters = switch (from.toUpperCase(Locale.ROOT)) {
            case "MILLIMETER", "MM" -> value / 1000.0;
            case "CENTIMETER", "CM" -> value / 100.0;
            case "METER", "M" -> value;
            case "KILOMETER", "KM" -> value * 1000.0;
            case "INCH", "IN" -> value * 0.0254;
            case "FOOT", "FT" -> value * 0.3048;
            case "YARD", "YD" -> value * 0.9144;
            case "MILE", "MI" -> value * 1609.344;
            default -> throw new QuantityMeasurementException("Unsupported length unit", "INVALID_UNIT");
        };

        return switch (to.toUpperCase(Locale.ROOT)) {
            case "MILLIMETER", "MM" -> meters * 1000.0;
            case "CENTIMETER", "CM" -> meters * 100.0;
            case "METER", "M" -> meters;
            case "KILOMETER", "KM" -> meters / 1000.0;
            case "INCH", "IN" -> meters / 0.0254;
            case "FOOT", "FT" -> meters / 0.3048;
            case "YARD", "YD" -> meters / 0.9144;
            case "MILE", "MI" -> meters / 1609.344;
            default -> throw new QuantityMeasurementException("Unsupported length unit", "INVALID_UNIT");
        };
    }

    private double convertVolume(double value, String from, String to) {
        double liters = switch (from.toUpperCase(Locale.ROOT)) {
            case "MILLILITER", "ML" -> value / 1000.0;
            case "LITER", "L" -> value;
            case "GALLON", "GAL" -> value * 3.78541;
            case "PINT", "PT" -> value * 0.473176;
            case "CUP" -> value * 0.24;
            default -> throw new QuantityMeasurementException("Unsupported volume unit", "INVALID_UNIT");
        };

        return switch (to.toUpperCase(Locale.ROOT)) {
            case "MILLILITER", "ML" -> liters * 1000.0;
            case "LITER", "L" -> liters;
            case "GALLON", "GAL" -> liters / 3.78541;
            case "PINT", "PT" -> liters / 0.473176;
            case "CUP" -> liters / 0.24;
            default -> throw new QuantityMeasurementException("Unsupported volume unit", "INVALID_UNIT");
        };
    }

    private double convertWeight(double value, String from, String to) {
        double kilograms = switch (from.toUpperCase(Locale.ROOT)) {
            case "MILLIGRAM", "MG" -> value / 1_000_000.0;
            case "GRAM", "G" -> value / 1000.0;
            case "KILOGRAM", "KG" -> value;
            case "POUND", "LB" -> value * 0.453592;
            case "OUNCE", "OZ" -> value * 0.0283495;
            case "TON" -> value * 907.185;
            default -> throw new QuantityMeasurementException("Unsupported weight unit", "INVALID_UNIT");
        };

        return switch (to.toUpperCase(Locale.ROOT)) {
            case "MILLIGRAM", "MG" -> kilograms * 1_000_000.0;
            case "GRAM", "G" -> kilograms * 1000.0;
            case "KILOGRAM", "KG" -> kilograms;
            case "POUND", "LB" -> kilograms / 0.453592;
            case "OUNCE", "OZ" -> kilograms / 0.0283495;
            case "TON" -> kilograms / 907.185;
            default -> throw new QuantityMeasurementException("Unsupported weight unit", "INVALID_UNIT");
        };
    }

    private double convertTemperature(double value, String from, String to) {
        double celsius = switch (from.toUpperCase(Locale.ROOT)) {
            case "CELSIUS", "°C" -> value;
            case "FAHRENHEIT", "°F" -> (value - 32) * 5 / 9;
            case "KELVIN", "K" -> value - 273.15;
            default -> throw new QuantityMeasurementException("Unsupported temperature unit", "INVALID_UNIT");
        };

        return switch (to.toUpperCase(Locale.ROOT)) {
            case "CELSIUS", "°C" -> celsius;
            case "FAHRENHEIT", "°F" -> (celsius * 9 / 5) + 32;
            case "KELVIN", "K" -> celsius + 273.15;
            default -> throw new QuantityMeasurementException("Unsupported temperature unit", "INVALID_UNIT");
        };
    }

    @Override
    public List<QuantityMeasurementDTO> getAllHistory() {
        List<QuantityMeasurementEntity> entities = repository.findAll();
        return QuantityMeasurementDTO.fromEntityList(entities);
    }

    @Override
    public List<QuantityMeasurementDTO> getByOperation(String operation) {
        if (operation == null || operation.trim().isEmpty()) {
            throw new QuantityMeasurementException(
                    "Operation type cannot be empty",
                    "INVALID_OPERATION"
            );
        }

        List<QuantityMeasurementEntity> entities = repository.findByOperation(operation.toUpperCase());
        return QuantityMeasurementDTO.fromEntityList(entities);
    }

    @Override
    public List<QuantityMeasurementDTO> getByMeasurementType(String measurementType) {
        if (measurementType == null || measurementType.trim().isEmpty()) {
            throw new QuantityMeasurementException(
                    "Measurement type cannot be empty",
                    "INVALID_MEASUREMENT_TYPE"
            );
        }

        List<QuantityMeasurementEntity> entities = repository.findByThisMeasurementType(measurementType.toUpperCase());
        return QuantityMeasurementDTO.fromEntityList(entities);
    }

    @Override
    public List<QuantityMeasurementDTO> getErrorOperations() {
        List<QuantityMeasurementEntity> entities = repository.findByIsErrorTrue();
        return QuantityMeasurementDTO.fromEntityList(entities);
    }
}
