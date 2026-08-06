package com.biotrace.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Tipo de prueba de laboratorio (potasio, hemoglobina, creatinina...)
 * junto con sus rangos de referencia.
 *
 * Los rangos viven en base de datos y no en el código: así se pueden
 * ajustar por laboratorio sin recompilar la aplicación.
 */
@Entity
@Table(name = "test_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código corto de la prueba: "K" para potasio, "HGB" para hemoglobina...
    @NotBlank(message = "El código es obligatorio")
    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 100)
    private String name;

    // Unidad de medida: mmol/L, g/dL, mg/dL...
    @NotBlank(message = "La unidad es obligatoria")
    @Column(nullable = false, length = 20)
    private String unit;

    // --- Rango de referencia: fuera de aquí el valor es "anormal" ---
    @NotNull
    @Column(name = "reference_min", nullable = false, precision = 10, scale = 3)
    private BigDecimal referenceMin;

    @NotNull
    @Column(name = "reference_max", nullable = false, precision = 10, scale = 3)
    private BigDecimal referenceMax;

    // --- Valores críticos (valores pánico): fuera de aquí hay riesgo vital ---
    // Son los que disparan una alerta de severidad CRÍTICA.
    @Column(name = "critical_min", precision = 10, scale = 3)
    private BigDecimal criticalMin;

    @Column(name = "critical_max", precision = 10, scale = 3)
    private BigDecimal criticalMax;
}