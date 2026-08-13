package com.biotrace.api.repository;

import com.biotrace.api.model.LabResult;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a datos de los resultados de laboratorio.
 */
@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    // Carga paciente y tipo de prueba en la misma consulta (JOIN).
    // Sin esto, al convertir a DTO fuera de la transacción salta
    // LazyInitializationException; y además evita el problema N+1.
    @EntityGraph(attributePaths = {"patient", "testType"})
    List<LabResult> findByPatientIdOrderByMeasuredAtDesc(Long patientId);
}