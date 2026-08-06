package com.biotrace.api.dto;

import com.biotrace.api.model.Alert;
import com.biotrace.api.model.AlertSeverity;
import com.biotrace.api.model.AlertStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Alerta tal como la ve el personal sanitario.
 *
 * Incluye el contexto clínico completo (paciente, prueba, valor y rango)
 * para que quien la reciba pueda decidir sin consultar otra pantalla.
 */
public record AlertResponse(
        Long id,
        AlertSeverity severity,
        AlertStatus status,
        String patientName,
        String medicalRecordNumber,
        String testName,
        BigDecimal value,
        String unit,
        BigDecimal referenceMin,
        BigDecimal referenceMax,
        LocalDateTime measuredAt,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {
    public static AlertResponse from(Alert alert) {
        var result = alert.getLabResult();
        var type = result.getTestType();
        var patient = result.getPatient();

        return new AlertResponse(
                alert.getId(),
                alert.getSeverity(),
                alert.getStatus(),
                patient.getFullName(),
                patient.getMedicalRecordNumber(),
                type.getName(),
                result.getValue(),
                type.getUnit(),
                type.getReferenceMin(),
                type.getReferenceMax(),
                result.getMeasuredAt(),
                alert.getCreatedAt(),
                alert.getReviewedAt()
        );
    }
}