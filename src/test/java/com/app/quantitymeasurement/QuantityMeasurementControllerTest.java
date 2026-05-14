package com.app.quantitymeasurement;

import com.app.quantitymeasurement.dto.QuantityDTO;
import com.app.quantitymeasurement.dto.QuantityMeasurementDTO;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.app.quantitymeasurement.service.QuantityMeasurementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests using Mockito with a mocked repository (mock database).
 */
@ExtendWith(MockitoExtension.class)
public class QuantityMeasurementControllerTest {

    private QuantityDTO testQuantityDTO;

    @Mock
    private QuantityMeasurementRepository mockRepository;

    @InjectMocks
    private QuantityMeasurementServiceImpl service;

    @BeforeEach
    public void setUp() {
        testQuantityDTO = new QuantityDTO();
        testQuantityDTO.setValue(10.0);
        testQuantityDTO.setUnit("METER");
        testQuantityDTO.setMeasurementType("LENGTH");
        testQuantityDTO.setOperationType("ADD");
        testQuantityDTO.setSecondValue(50.0);
        testQuantityDTO.setSecondUnit("CENTIMETER");
        testQuantityDTO.setSecondMeasurementType("LENGTH");
    }

    @Test
    public void testPerformOperationAdd_WithUnitConversion() {
        when(mockRepository.save(any(QuantityMeasurementEntity.class))).thenAnswer(invocation -> {
            QuantityMeasurementEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        QuantityMeasurementDTO result = service.performOperation(testQuantityDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ADD", result.getOperation());
        assertEquals("METER", result.getResultUnit());
        assertEquals(10.5, result.getResultValue(), 0.0001);
        verify(mockRepository, times(1)).save(any(QuantityMeasurementEntity.class));
    }

    @Test
    public void testPerformOperationConvert_Length() {
        testQuantityDTO.setOperationType("CONVERT");

        when(mockRepository.save(any(QuantityMeasurementEntity.class))).thenAnswer(invocation -> {
            QuantityMeasurementEntity entity = invocation.getArgument(0);
            entity.setId(2L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        QuantityMeasurementDTO result = service.performOperation(testQuantityDTO);

        assertEquals(2L, result.getId());
        assertEquals("CONVERT", result.getOperation());
        assertEquals("CENTIMETER", result.getResultUnit());
        assertEquals(1000.0, result.getResultValue(), 0.0001);
    }

    @Test
    public void testPerformOperationDivide_ByZeroThrowsException() {
        testQuantityDTO.setOperationType("DIVIDE");
        testQuantityDTO.setSecondValue(0.0);

        QuantityMeasurementException ex = assertThrows(
                QuantityMeasurementException.class,
                () -> service.performOperation(testQuantityDTO)
        );

        assertEquals("Cannot divide by zero", ex.getMessage());
    }

    @Test
    public void testPerformOperationInvalidMeasurementTypeCombination_ThrowsException() {
        testQuantityDTO.setOperationType("ADD");
        testQuantityDTO.setSecondMeasurementType("WEIGHT");
        testQuantityDTO.setSecondUnit("KG");

        QuantityMeasurementException ex = assertThrows(
                QuantityMeasurementException.class,
                () -> service.performOperation(testQuantityDTO)
        );

        assertEquals("MEASUREMENT_TYPE_MISMATCH", ex.getErrorCode());
    }

    @Test
    public void testGetAllHistory_MapsEntityListToDTOList() {
        QuantityMeasurementEntity entity = new QuantityMeasurementEntity();
        entity.setId(100L);
        entity.setThisValue(1.0);
        entity.setThisUnit("METER");
        entity.setThisMeasurementType("LENGTH");
        entity.setThatValue(1.0);
        entity.setThatUnit("METER");
        entity.setThatMeasurementType("LENGTH");
        entity.setOperation("ADD");
        entity.setResultValue(2.0);
        entity.setResultUnit("METER");
        entity.setResultMeasurementType("LENGTH");
        entity.setResultString("1 + 1 = 2");
        entity.setError(false);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        when(mockRepository.findAll()).thenReturn(List.of(entity));

        List<QuantityMeasurementDTO> history = service.getAllHistory();

        assertEquals(1, history.size());
        assertEquals(100L, history.get(0).getId());
        assertEquals(2.0, history.get(0).getResultValue(), 0.0001);
    }

    @Test
    public void testPersistedEntityContainsBothOperands() {
        when(mockRepository.save(any(QuantityMeasurementEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.performOperation(testQuantityDTO);

        ArgumentCaptor<QuantityMeasurementEntity> captor = ArgumentCaptor.forClass(QuantityMeasurementEntity.class);
        verify(mockRepository).save(captor.capture());
        QuantityMeasurementEntity saved = captor.getValue();

        assertEquals(10.0, saved.getThisValue(), 0.0001);
        assertEquals("METER", saved.getThisUnit());
        assertEquals(50.0, saved.getThatValue(), 0.0001);
        assertEquals("CENTIMETER", saved.getThatUnit());
    }
}
