package com.biotrace.api.security;

import com.biotrace.api.model.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba que el registro público no permite autoasignarse ADMIN.
 */
class RegistrationPolicyTest {

    // Usuario con sesión iniciada y el rol indicado
    private Authentication loggedInAs(String role) {
        return UsernamePasswordAuthenticationToken.authenticated(
                "usuario", null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    // Visitante sin token, como lo representa Spring Security
    private Authentication anonymous() {
        return new AnonymousAuthenticationToken(
                "clave", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
    }

    @Test
    @DisplayName("Un visitante anónimo que pide ADMIN se queda en STAFF")
    void anonymousCannotBecomeAdmin() {
        assertThat(RegistrationPolicy.resolveRole(Role.ADMIN, anonymous())).isEqualTo(Role.STAFF);
        assertThat(RegistrationPolicy.resolveRole(Role.ADMIN, null)).isEqualTo(Role.STAFF);
    }

    @Test
    @DisplayName("Un STAFF no puede crear administradores")
    void staffCannotCreateAdmins() {
        assertThat(RegistrationPolicy.resolveRole(Role.ADMIN, loggedInAs("STAFF"))).isEqualTo(Role.STAFF);
    }

    @Test
    @DisplayName("Un ADMIN puede crear usuarios con el rol que elija")
    void adminChoosesRole() {
        assertThat(RegistrationPolicy.resolveRole(Role.ADMIN, loggedInAs("ADMIN"))).isEqualTo(Role.ADMIN);
        assertThat(RegistrationPolicy.resolveRole(Role.STAFF, loggedInAs("ADMIN"))).isEqualTo(Role.STAFF);
    }

    @Test
    @DisplayName("Sin rol en la petición se crea STAFF")
    void defaultsToStaff() {
        assertThat(RegistrationPolicy.resolveRole(null, loggedInAs("ADMIN"))).isEqualTo(Role.STAFF);
        assertThat(RegistrationPolicy.resolveRole(null, anonymous())).isEqualTo(Role.STAFF);
    }
}
