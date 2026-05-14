package com.app.quantitymeasurement.exception;

/**
 * Custom exception for Quantity Measurement operations
 */
public class QuantityMeasurementException extends RuntimeException {

    private String errorCode;
    private String details;

    public QuantityMeasurementException(String message) {
        super(message);
        this.errorCode = "ERROR";
    }

    public QuantityMeasurementException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public QuantityMeasurementException(String message, String errorCode, String details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public QuantityMeasurementException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }
}
