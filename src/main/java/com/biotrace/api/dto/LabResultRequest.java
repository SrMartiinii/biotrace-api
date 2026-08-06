package com.biotrace.api.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos que llegan al registrar un resultado de laboratorio.
 */
public record LabResultRequest(
        @NotNull(message = "El paciente es obligatorio")
        Long patientId,

        @NotNull(message = "El tipo de prueba es obligatorio")
        Long testTypeId,

        @NotNull(message = "El valor es obligatorio")
        BigDecimal value,

        @NotNull(message = "La fecha de medición es obligatoria")
        LocalDateTime measuredAt
) {}