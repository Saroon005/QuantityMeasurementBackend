package com.app.quantitymeasurement.controller;

import com.app.quantitymeasurement.dto.QuantityDTO;
import com.app.quantitymeasurement.dto.QuantityMeasurementDTO;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller for Quantity Measurement API
 * Provides endpoints for quantity operations and history management
 */
@CrossOrigin(origins = "http://localhost:3000") // Allow CORS for frontend development
@RestController
@RequestMapping("/api/quantity")
@Tag(name = "Quantity Measurement", description = "APIs for quantity measurement operations")
public class QuantityMeasurementController {

    private static final Logger log = LoggerFactory.getLogger(QuantityMeasurementController.class);

    private final IQuantityMeasurementService service;

    @Autowired
    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = service;
    }

    /**
     * POST endpoint to perform a quantity operation
     *
     * @param dto the quantity measurement request DTO with validation
     * @return ResponseEntity with the operation result
     */
    @PostMapping("/operate")
    @Operation(summary = "Perform a quantity operation", description = "Perform ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, or CONVERT operations")
    public ResponseEntity<?> performOperation(@Valid @RequestBody QuantityDTO dto) {
        log.info("Received {} request: {} {} {} with {} {} {}",
                dto.getOperationType(),
                dto.getValue(), dto.getUnit(), dto.getMeasurementType(),
                dto.getSecondValue(), dto.getSecondUnit(), dto.getSecondMeasurementType());
        QuantityMeasurementDTO result = service.performOperation(dto);
        log.info("Successfully performed operation with result: {}", result.getResultString());
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    /**
     * GET endpoint to retrieve all operation history
     *
     * @return ResponseEntity with list of all operations
     */
    @GetMapping("/history")
    @Operation(summary = "Get all operation history", description = "Retrieve all quantity measurement operations")
    public ResponseEntity<List<QuantityMeasurementDTO>> getAllHistory() {
        log.info("Received request to fetch all quantity measurement history");
        List<QuantityMeasurementDTO> history = service.getAllHistory();
        log.debug("Fetched {} history records", history.size());
        return new ResponseEntity<>(history, HttpStatus.OK);
    }

    /**
     * GET endpoint to retrieve operations by operation type
     *
     * @param type the operation type (ADD, SUBTRACT, MULTIPLY, DIVIDE, COMPARE, CONVERT)
     * @return ResponseEntity with filtered operations
     */
    @GetMapping("/history/operation/{type}")
    @Operation(summary = "Get operations by type", description = "Retrieve operations filtered by type")
    public ResponseEntity<List<QuantityMeasurementDTO>> getByOperation(@PathVariable String type) {
        log.info("Received request to fetch history for operation type: {}", type);
        List<QuantityMeasurementDTO> operations = service.getByOperation(type);
        log.debug("Fetched {} records for operation type: {}", operations.size(), type);
        return new ResponseEntity<>(operations, HttpStatus.OK);
    }

    /**
     * GET endpoint to retrieve operations by measurement type
     *
     * @param type the measurement type (LENGTH, VOLUME, WEIGHT, TEMPERATURE)
     * @return ResponseEntity with filtered operations
     */
    @GetMapping("/history/measurement/{type}")
    @Operation(summary = "Get operations by measurement type", description = "Retrieve operations filtered by measurement type")
    public ResponseEntity<List<QuantityMeasurementDTO>> getByMeasurementType(@PathVariable String type) {
        log.info("Received request to fetch history for measurement type: {}", type);
        List<QuantityMeasurementDTO> measurements = service.getByMeasurementType(type);
        log.debug("Fetched {} records for measurement type: {}", measurements.size(), type);
        return new ResponseEntity<>(measurements, HttpStatus.OK);
    }

    /**
     * GET endpoint to retrieve operations that resulted in errors
     *
     * @return ResponseEntity with error operations
     */
    @GetMapping("/errors")
    @Operation(summary = "Get error operations", description = "Retrieve all operations that resulted in errors")
    public ResponseEntity<List<QuantityMeasurementDTO>> getErrorOperations() {
        log.info("Received request to fetch all error operations");
        List<QuantityMeasurementDTO> errors = service.getErrorOperations();
        log.debug("Fetched {} error record(s)", errors.size());
        return new ResponseEntity<>(errors, HttpStatus.OK);
    }

    /**
     * Health check endpoint
     *
     * @return ResponseEntity with health status
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the API is running")
    public ResponseEntity<String> health() {
        log.info("Health check endpoint hit");
        return new ResponseEntity<>("Quantity Measurement API is running!", HttpStatus.OK);
    }
}
