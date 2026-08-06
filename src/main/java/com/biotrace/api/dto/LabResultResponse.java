package com.biotrace.api.dto;

import com.biotrace.api.model.LabResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos de un resultado que salen de la API.
 *
 * Aplana las relaciones: en vez de anidar el objeto Patient completo,
 * expone solo lo que el frontend necesita mostrar. Así se evita
 * arrastrar entidades lazy a la serialización.
 */
public record LabResultResponse(
        Long id,
        Long patientId,
        String patientName,
        String testCode,
        String testName,
        BigDecimal value,
        String unit,
        LocalDateTime measuredAt
) {
    public static LabResultResponse from(LabResult result) {
        return new LabResultResponse(
                result.getId(),
                result.getPatient().getId(),
                result.getPatient().getFullName(),
                result.getTestType().getCode(),
                result.getTestType().getName(),
                result.getValue(),
                result.getTestType().getUnit(),
                result.getMeasuredAt()
        );
    }
}