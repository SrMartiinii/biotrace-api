package com.biotrace.api.dto;

import com.biotrace.api.model.Patient;
import java.time.LocalDate;

/**
 * Datos de un paciente que salen de la API.
 */
public record PatientResponse(
        Long id,
        String medicalRecordNumber,
        String fullName,
        LocalDate birthDate
) {
    /**
     * Convierte la entidad al DTO. Método estático de fábrica: mantiene
     * la lógica de conversión junto al DTO y fuera del controller.
     */
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getMedicalRecordNumber(),
                patient.getFullName(),
                patient.getBirthDate()
        );
    }
}