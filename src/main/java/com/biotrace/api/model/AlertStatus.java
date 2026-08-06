package com.biotrace.api.model;

/**
 * Estado de gestión de una alerta: sirve para saber qué queda por atender.
 */
public enum AlertStatus {
    PENDING,    // Nadie la ha visto todavía
    REVIEWED,   // Alguien la ha revisado y actuado
    DISMISSED   // Revisada y descartada (p.ej. muestra hemolizada, falso positivo)
}