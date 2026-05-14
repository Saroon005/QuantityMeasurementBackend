package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for QuantityMeasurementEntity
 * Provides database operations for quantity measurements
 */
@Repository
public interface QuantityMeasurementRepository extends JpaRepository<QuantityMeasurementEntity, Long> {

    /**
     * Find all operations of a specific type
     *
     * @param operation the operation type (ADD, SUBTRACT, etc.)
     * @return list of operations matching the type
     */
    List<QuantityMeasurementEntity> findByOperation(String operation);

    /**
     * Find all measurements of a specific measurement type
     *
     * @param measurementType the measurement type (LENGTH, VOLUME, etc.)
     * @return list of measurements matching the type
     */
    List<QuantityMeasurementEntity> findByThisMeasurementType(String measurementType);

    /**
     * Find all operations created after a specific date
     *
     * @param date the date/time filter
     * @return list of operations created after the given date
     */
    List<QuantityMeasurementEntity> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Count successful operations of a specific type
     *
     * @param operation the operation type
     * @return count of successful operations
     */
    long countByOperationAndIsErrorFalse(String operation);

    /**
     * Find all operations that resulted in errors
     *
     * @return list of operations with errors
     */
    List<QuantityMeasurementEntity> findByIsErrorTrue();
}
