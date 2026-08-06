package com.biotrace.api.controller;

import com.biotrace.api.dto.TestTypeRequest;
import com.biotrace.api.dto.TestTypeResponse;
import com.biotrace.api.model.TestType;
import com.biotrace.api.repository.TestTypeRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de tipos de prueba y sus rangos de referencia.
 *
 * Que los rangos se gestionen por API y no estén fijos en el código
 * permite que cada laboratorio ajuste sus propios criterios.
 */
@RestController
@RequestMapping("/api/test-types")
@RequiredArgsConstructor
public class TestTypeController {

    private final TestTypeRepository testTypeRepository;

    /**
     * GET /api/test-types — lista todos los tipos de prueba.
     */
    @GetMapping
    public List<TestTypeResponse> findAll() {
        return testTypeRepository.findAll().stream()
                .map(TestTypeResponse::from)
                .toList();
    }

    /**
     * POST /api/test-types — da de alta un tipo de prueba con sus rangos.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TestTypeResponse create(@Valid @RequestBody TestTypeRequest request) {
        TestType type = new TestType();
        type.setCode(request.code());
        type.setName(request.name());
        type.setUnit(request.unit());
        type.setReferenceMin(request.referenceMin());
        type.setReferenceMax(request.referenceMax());
        type.setCriticalMin(request.criticalMin());
        type.setCriticalMax(request.criticalMax());
        return TestTypeResponse.from(testTypeRepository.save(type));
    }
}