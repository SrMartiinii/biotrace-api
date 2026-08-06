package com.biotrace.api.controller;

import com.biotrace.api.dto.LabResultRequest;
import com.biotrace.api.dto.LabResultResponse;
import com.biotrace.api.service.LabResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de resultados de laboratorio.
 *
 * Registrar un resultado dispara automáticamente su evaluación:
 * el cliente no tiene que pedir la comprobación por separado.
 */
@RestController
@RequestMapping("/api/lab-results")
@RequiredArgsConstructor
public class LabResultController {

    // Este controller sí usa el servicio, no el repositorio:
    // hay lógica de negocio detrás, no es un CRUD plano
    private final LabResultService labResultService;

    /**
     * POST /api/lab-results — registra un resultado y evalúa si genera alerta.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LabResultResponse register(@Valid @RequestBody LabResultRequest request) {
        var result = labResultService.register(
                request.patientId(),
                request.testTypeId(),
                request.value(),
                request.measuredAt()
        );
        return LabResultResponse.from(result);
    }

    /**
     * GET /api/lab-results/patient/{patientId} — histórico de un paciente.
     */
    @GetMapping("/patient/{patientId}")
    public List<LabResultResponse> findByPatient(@PathVariable Long patientId) {
        return labResultService.findByPatient(patientId).stream()
                .map(LabResultResponse::from)
                .toList();
    }
}