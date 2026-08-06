package com.biotrace.api.model;

/**
 * Roles de usuario del sistema.
 *
 * STAFF: personal sanitario. Consulta y atiende alertas.
 * ADMIN: además gestiona pacientes y configura los rangos de referencia.
 */
public enum Role {
    STAFF,
    ADMIN
}