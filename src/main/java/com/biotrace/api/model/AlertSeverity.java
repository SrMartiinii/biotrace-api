package com.biotrace.api.model;

/**
 * Gravedad de una alerta, según cuánto se desvía el valor de lo normal.
 */
public enum AlertSeverity {
    LOW,        // Por debajo del rango de referencia, sin llegar a crítico
    HIGH,       // Por encima del rango de referencia, sin llegar a crítico
    CRITICAL    // Fuera de los valores críticos: riesgo vital, atención inmediata
}