package com.biotrace.api.repository;

import com.biotrace.api.model.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a datos de los resultados de laboratorio.
 */
@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    // Todos los resultados de un paciente, del más reciente al más antiguo.
    // "OrderByMeasuredAtDesc" → ORDER BY measured_at DESC
    List<LabResult> findByPatientIdOrderByMeasuredAtDesc(Long patientId);
}