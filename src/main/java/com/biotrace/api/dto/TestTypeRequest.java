package com.biotrace.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Datos que llegan al dar de alta un tipo de prueba con sus rangos.
 */
public record TestTypeRequest(
        @NotBlank(message = "El código es obligatorio")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "La unidad es obligatoria")
        String unit,

        @NotNull(message = "El mínimo de referencia es obligatorio")
        BigDecimal referenceMin,

        @NotNull(message = "El máximo de referencia es obligatorio")
        BigDecimal referenceMax,

        // Los umbrales críticos son opcionales: no toda prueba tiene definido
        // un valor de riesgo vital
        BigDecimal criticalMin,
        BigDecimal criticalMax
) {}