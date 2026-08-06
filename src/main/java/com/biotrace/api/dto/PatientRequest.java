package com.biotrace.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Datos que llegan al crear un paciente.
 *
 * Es un record: clase inmutable con constructor, getters, equals y toString
 * generados por el compilador. Ideal para DTOs, que solo transportan datos.
 */
public record PatientRequest(
        @NotBlank(message = "El NHC es obligatorio")
        String medicalRecordNumber,

        @NotBlank(message = "El nombre es obligatorio")
        String fullName,

        LocalDate birthDate
) {}