package com.biotrace.api.repository;

import com.biotrace.api.model.Alert;
import com.biotrace.api.model.AlertStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de las alertas generadas.
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // Alertas filtradas por estado (las PENDING son las que interesan al personal).
    // Ordenadas por gravedad y luego por antigüedad: lo más grave y más viejo arriba.
    // @EntityGraph carga las relaciones en la misma consulta: evita el
    // LazyInitializationException al mapear a DTO y el problema N+1.
    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    List<Alert> findByStatusOrderBySeverityDescCreatedAtAsc(AlertStatus status);

    // Alertas ya atendidas, las más recientes primero
    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    List<Alert> findByStatusNotOrderByReviewedAtDesc(AlertStatus status);

    // findById heredado deja las relaciones lazy; esta versión las trae
    // en la misma consulta para poder mapear a DTO fuera de la transacción.
    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    Optional<Alert> findWithDetailsById(Long id);

    // Cuántas alertas hay en un estado dado. Útil para el contador del dashboard.
    long countByStatus(AlertStatus status);
}