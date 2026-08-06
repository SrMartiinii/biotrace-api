package com.biotrace.api.dto;

import com.biotrace.api.model.TestType;
import java.math.BigDecimal;

/**
 * Datos de un tipo de prueba que salen de la API.
 */
public record TestTypeResponse(
        Long id,
        String code,
        String name,
        String unit,
        BigDecimal referenceMin,
        BigDecimal referenceMax,
        BigDecimal criticalMin,
        BigDecimal criticalMax
) {
    public static TestTypeResponse from(TestType type) {
        return new TestTypeResponse(
                type.getId(),
                type.getCode(),
                type.getName(),
                type.getUnit(),
                type.getReferenceMin(),
                type.getReferenceMax(),
                type.getCriticalMin(),
                type.getCriticalMax()
        );
    }
}