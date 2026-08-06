package com.biotrace.api.controller;

import com.biotrace.api.dto.PatientRequest;
import com.biotrace.api.dto.PatientResponse;
import com.biotrace.api.model.Patient;
import com.biotrace.api.repository.PatientRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de pacientes.
 */
@RestController                         // @Controller + @ResponseBody: devuelve JSON, no vistas
@RequestMapping("/api/patients")        // Prefijo común de todas las rutas de esta clase
@RequiredArgsConstructor
public class PatientController {

    private final PatientRepository patientRepository;

    /**
     * GET /api/patients — lista todos los pacientes.
     */
    @GetMapping
    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream()
                .map(PatientResponse::from)     // Entidad → DTO
                .toList();
    }

    /**
     * GET /api/patients/{id} — un paciente concreto.
     */
    @GetMapping("/{id}")
    public PatientResponse findById(@PathVariable Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado: " + id));
        return PatientResponse.from(patient);
    }

    /**
     * POST /api/patients — crea un paciente.
     *
     * @Valid dispara las validaciones del DTO. Si fallan, salta
     * MethodArgumentNotValidException y la captura GlobalExceptionHandler.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)     // 201 en vez del 200 por defecto
    public PatientResponse create(@Valid @RequestBody PatientRequest request) {
        Patient patient = new Patient();
        patient.setMedicalRecordNumber(request.medicalRecordNumber());
        patient.setFullName(request.fullName());
        patient.setBirthDate(request.birthDate());
        return PatientResponse.from(patientRepository.save(patient));
    }
}