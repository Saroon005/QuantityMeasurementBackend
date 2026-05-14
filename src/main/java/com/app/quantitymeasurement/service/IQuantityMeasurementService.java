package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.dto.QuantityDTO;
import com.app.quantitymeasurement.dto.QuantityMeasurementDTO;
import java.util.List;

/**
 * Service interface for quantity measurement operations
 * Defines business logic contract for quantity operations
 */
public interface IQuantityMeasurementService {

    /**
     * Perform a quantity operation
     *
     * @param dto the quantity measurement request DTO
     * @return the result as QuantityMeasurementDTO
     */
    QuantityMeasurementDTO performOperation(QuantityDTO dto);

    /**
     * Get all operation history
     *
     * @return list of all operations
     */
    List<QuantityMeasurementDTO> getAllHistory();

    /**
     * Get operations by type
     *
     * @param operation the operation type (ADD, SUBTRACT, etc.)
     * @return list of operations of that type
     */
    List<QuantityMeasurementDTO> getByOperation(String operation);

    /**
     * Get operations by measurement type
     *
     * @param measurementType the measurement type (LENGTH, VOLUME, etc.)
     * @return list of operations for that measurement type
     */
    List<QuantityMeasurementDTO> getByMeasurementType(String measurementType);

    /**
     * Get operations that resulted in errors
     *
     * @return list of failed operations
     */
    List<QuantityMeasurementDTO> getErrorOperations();
}
