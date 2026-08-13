package com.biotrace.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un resultado concreto de laboratorio: qué prueba, a qué paciente,
 * qué valor salió y cuándo.
 *
 * Es el disparador del sistema: cada vez que se guarda uno,
 * el servicio comprueba si su valor cae fuera de los rangos
 * definidos en su TestType y, si procede, genera una Alert.
 */
@Entity
@Table(name = "lab_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos resultados pertenecen a un paciente (relación N:1).
    // LAZY = no carga el paciente de BD hasta que alguien lo pide.
    // Con EAGER, cada consulta de resultados traería también todos los pacientes.
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)  // columna de clave foránea
    private Patient patient;

    // Muchos resultados son del mismo tipo de prueba (relación N:1)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;

    // El valor medido. BigDecimal por precisión: en clínica el redondeo importa
    // 'value' es palabra reservada en H2 (y en otros dialectos).
    // Renombrar la columna evita depender del motor de base de datos.
    @NotNull
    @Column(name = "result_value", nullable = false, precision = 10, scale = 3)
    private BigDecimal value;

    // Cuándo se obtuvo el resultado
    @NotNull
    @Column(name = "measured_at", nullable = false)
    private LocalDateTime measuredAt;
}