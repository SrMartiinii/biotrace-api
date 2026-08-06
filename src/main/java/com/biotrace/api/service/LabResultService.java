package com.biotrace.api.service;

import com.biotrace.api.model.Alert;
import com.biotrace.api.model.LabResult;
import com.biotrace.api.model.Patient;
import com.biotrace.api.model.TestType;
import com.biotrace.api.repository.LabResultRepository;
import com.biotrace.api.repository.PatientRepository;
import com.biotrace.api.repository.TestTypeRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Registro y consulta de resultados de laboratorio.
 *
 * Orquesta el flujo principal de BioTrace: recibe un resultado, lo persiste
 * y delega en AlertService la decisión de si hay que avisar. Este servicio
 * NO sabe cómo se decide una alerta — solo sabe a quién preguntárselo.
 */
@Service
@RequiredArgsConstructor
public class LabResultService {

    // Logger: deja rastro en consola de lo que va pasando.
    // En un sistema clínico la trazabilidad no es opcional.
    private static final Logger log = LoggerFactory.getLogger(LabResultService.class);

    private final LabResultRepository labResultRepository;
    private final PatientRepository patientRepository;
    private final TestTypeRepository testTypeRepository;
    private final AlertService alertService;

    /**
     * Registra un nuevo resultado y dispara su evaluación.
     *
     * Todo ocurre dentro de una única transacción: si la generación de la alerta
     * fallara, el resultado tampoco se guarda. Evita el peor escenario posible:
     * un valor crítico registrado en base de datos sin su alerta correspondiente.
     *
     * @param patientId  id del paciente
     * @param testTypeId id del tipo de prueba
     * @param value      valor medido
     * @param measuredAt momento de la medición
     * @return el resultado ya persistido
     */
    @Transactional
    public LabResult register(Long patientId, Long testTypeId,
                              BigDecimal value, LocalDateTime measuredAt) {

        // Recuperamos las entidades relacionadas. orElseThrow evita seguir
        // adelante con referencias nulas si el id no existe.
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado: " + patientId));

        TestType testType = testTypeRepository.findById(testTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de prueba no encontrado: " + testTypeId));

        LabResult result = new LabResult();
        result.setPatient(patient);
        result.setTestType(testType);
        result.setValue(value);
        result.setMeasuredAt(measuredAt);

        LabResult saved = labResultRepository.save(result);

        // Aquí está la clave del sistema: cada resultado guardado se evalúa
        // automáticamente. Nadie tiene que acordarse de revisarlo a mano.
        Optional<Alert> alert = alertService.evaluateResult(saved);

        alert.ifPresent(a -> log.warn(
                "Alerta {} generada para el resultado {} ({} = {} {})",
                a.getSeverity(), saved.getId(), testType.getCode(), value, testType.getUnit()));

        return saved;
    }

    /**
     * Histórico de resultados de un paciente, del más reciente al más antiguo.
     */
    @Transactional(readOnly = true)
    public List<LabResult> findByPatient(Long patientId) {
        return labResultRepository.findByPatientIdOrderByMeasuredAtDesc(patientId);
    }
}