package com.biotrace.api.controller;

import com.biotrace.api.dto.AlertResponse;
import com.biotrace.api.model.AlertStatus;
import com.biotrace.api.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de alertas: lo que consulta el personal sanitario.
 */
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    /**
     * GET /api/alerts/pending — alertas por atender, las más graves primero.
     */
    @GetMapping("/pending")
    public List<AlertResponse> findPending() {
        return alertService.findPending().stream()
                .map(AlertResponse::from)
                .toList();
    }

    /**
     * GET /api/alerts/reviewed — histórico de alertas ya atendidas.
     */
    @GetMapping("/reviewed")
    public List<AlertResponse> findReviewed() {
        return alertService.findReviewed().stream()
                .map(AlertResponse::from)
                .toList();
    }

    /**
     * PATCH /api/alerts/{id}/status — marca una alerta como revisada o descartada.
     *
     * PATCH y no PUT porque solo se modifica un campo, no el recurso entero.
     */
    @PatchMapping("/{id}/status")
    public AlertResponse updateStatus(@PathVariable Long id,
                                      @RequestParam AlertStatus status) {
        return AlertResponse.from(alertService.review(id, status));
    }
}