package com.biotrace.api.security;

import com.biotrace.api.model.Role;
import org.springframework.security.core.Authentication;

/**
 * Decide con qué rol se crea un usuario nuevo.
 *
 * El registro es público, así que no podemos fiarnos del rol que llega
 * en la petición: cualquiera podría pedir ADMIN y quedarse con el sistema.
 * Regla: solo un ADMIN con sesión puede crear usuarios con el rol que elija;
 * el resto de altas (anónimas o hechas por STAFF) siempre quedan como STAFF.
 */
public final class RegistrationPolicy {

    private RegistrationPolicy() {
        // Clase de utilidades: no se instancia
    }

    /**
     * @param requested rol pedido en el body (puede venir vacío)
     * @param caller    quién hace la petición (anónimo si no hay token)
     * @return el rol que se va a guardar de verdad
     */
    public static Role resolveRole(Role requested, Authentication caller) {
        boolean callerIsAdmin = caller != null
                && caller.isAuthenticated()
                && caller.getAuthorities().stream()
                        .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (callerIsAdmin && requested != null) {
            return requested;
        }
        return Role.STAFF;
    }
}
