package com.biotrace.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Aviso generado automáticamente cuando un LabResult cae fuera
 * de los rangos definidos para su tipo de prueba.
 *
 * No se crea a mano: la genera AlertService a partir del resultado.
 */
@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación 1:1 con el resultado que la originó.
    // unique = true garantiza que un resultado no genere dos alertas.
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lab_result_id", nullable = false, unique = true)
    private LabResult labResult;

    // @Enumerated(STRING) guarda el texto ("CRITICAL") en vez del número de orden.
    // Con ORDINAL, añadir un valor al enum corrompería los datos ya guardados.
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertSeverity severity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertStatus status;

    // Cuándo saltó la alerta
    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Cuándo alguien la atendió. Null mientras siga en PENDING
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
}