package com.biotrace.api.repository;

import com.biotrace.api.model.Alert;
import com.biotrace.api.model.AlertStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    List<Alert> findByStatusOrderBySeverityDescCreatedAtAsc(AlertStatus status);

    // findById heredado deja las relaciones lazy; esta versión las trae
    // en la misma consulta para poder mapear a DTO fuera de la transacción.
    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    Optional<Alert> findWithDetailsById(Long id);

    long countByStatus(AlertStatus status);
}