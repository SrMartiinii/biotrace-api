package com.biotrace.api.repository;

import com.biotrace.api.model.Alert;
import com.biotrace.api.model.AlertStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // @EntityGraph le dice a JPA que cargue estas relaciones en la MISMA
    // consulta (con JOIN), en vez de dejarlas lazy. Dos motivos:
    //  1. Evita el LazyInitializationException al mapear a DTO fuera de la transacción
    //  2. Evita el problema N+1: sin esto, cada alerta lanzaría 3 consultas extra
    @EntityGraph(attributePaths = {"labResult", "labResult.testType", "labResult.patient"})
    List<Alert> findByStatusOrderBySeverityDescCreatedAtAsc(AlertStatus status);

    long countByStatus(AlertStatus status);
}