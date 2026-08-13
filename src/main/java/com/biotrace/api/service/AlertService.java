package com.biotrace.api.service;

import com.biotrace.api.model.*;
import com.biotrace.api.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de generación y gestión de alertas.
 *
 * Es el núcleo de BioTrace: aquí se decide si un resultado de laboratorio
 * merece un aviso y con qué gravedad. Vive en la capa de servicio a propósito,
 * fuera de las entidades y de los controllers: así se puede testear sola
 * y reutilizar desde cualquier punto de entrada.
 */
@Service                    // Marca la clase como bean de servicio para Spring
@RequiredArgsConstructor    // Lombok: constructor con los campos final → inyección por constructor
public class AlertService {

    // Inyección por constructor (no @Autowired en el campo).
    // Ventajas: el campo puede ser final, y en un test puedes pasar un mock
    // sin necesitar el contexto de Spring.
    private final AlertRepository alertRepository;

    /**
     * Evalúa un resultado y, si está fuera de rango, crea la alerta correspondiente.
     *
     * @param result el resultado recién registrado
     * @return la alerta creada, o vacío si el valor era normal
     */
    @Transactional
    public Optional<Alert> evaluateResult(LabResult result) {

        // Calculamos la gravedad. Si es null, el valor estaba dentro de lo normal
        AlertSeverity severity = determineSeverity(result);

        if (severity == null) {
            return Optional.empty();    // Valor normal: no hay nada que avisar
        }

        Alert alert = new Alert();
        alert.setLabResult(result);
        alert.setSeverity(severity);
        alert.setStatus(AlertStatus.PENDING);   // Nace pendiente de revisión
        alert.setCreatedAt(LocalDateTime.now());

        return Optional.of(alertRepository.save(alert));
    }

    /**
     * Decide la gravedad comparando el valor con los rangos de su tipo de prueba.
     *
     * Orden de comprobación: primero lo crítico (riesgo vital), luego lo
     * simplemente anormal. Si se comprobara al revés, un valor crítico
     * se marcaría como HIGH y perdería prioridad en la lista.
     *
     * @return la gravedad, o null si el valor es normal
     */
    private AlertSeverity determineSeverity(LabResult result) {
        TestType type = result.getTestType();
        BigDecimal value = result.getValue();

        // --- Valores críticos (valores pánico): riesgo vital ---
        // Son opcionales: no toda prueba tiene definido un umbral crítico
        if (type.getCriticalMin() != null && value.compareTo(type.getCriticalMin()) < 0) {
            return AlertSeverity.CRITICAL;
        }
        if (type.getCriticalMax() != null && value.compareTo(type.getCriticalMax()) > 0) {
            return AlertSeverity.CRITICAL;
        }

        // --- Fuera del rango de referencia, pero sin riesgo inmediato ---
        if (value.compareTo(type.getReferenceMin()) < 0) {
            return AlertSeverity.LOW;
        }
        if (value.compareTo(type.getReferenceMax()) > 0) {
            return AlertSeverity.HIGH;
        }

        return null;    // Dentro de rango: todo normal
    }

    /**
     * Devuelve las alertas pendientes, las más graves y antiguas primero.
     */
    @Transactional(readOnly = true)
    public List<Alert> findPending() {
        return alertRepository.findByStatusOrderBySeverityDescCreatedAtAsc(AlertStatus.PENDING);
    }

    /**
     * Alertas ya gestionadas (revisadas o descartadas), las más recientes primero.
     */
    @Transactional(readOnly = true)
    public List<Alert> findReviewed() {
        return alertRepository.findByStatusNotOrderByReviewedAtDesc(AlertStatus.PENDING);
    }

    /**
     * Marca una alerta como atendida por el personal.
     */
    @Transactional
    public Alert review(Long alertId, AlertStatus newStatus) {
        Alert alert = alertRepository.findWithDetailsById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alerta no encontrada: " + alertId));

        alert.setStatus(newStatus);
        alert.setReviewedAt(LocalDateTime.now());
        return alertRepository.save(alert);
    }
}