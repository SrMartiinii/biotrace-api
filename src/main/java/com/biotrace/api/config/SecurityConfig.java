package com.biotrace.api.config;

import com.biotrace.api.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de seguridad de la API.
 *
 * Spring Security 7 (Spring Boot 4) exige el "Lambda DSL": el estilo
 * antiguo encadenado con .and() ya no compila.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity        // Habilita @PreAuthorize en métodos concretos
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CSRF protege formularios con sesión y cookies. En una API stateless
            // con JWT no aporta nada y rompería todas las peticiones.
            // OJO: en Boot 4 viene activado por defecto también para APIs.
            .csrf(csrf -> csrf.disable())

            // Sin sesiones de servidor: cada petición se autentica por su token.
            // Es lo que permite escalar horizontalmente sin sesiones compartidas.
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                    // Login y registro tienen que ser públicos: si no,
                    // nadie podría obtener nunca un token
                    .requestMatchers("/api/auth/**").permitAll()

                    // Configurar rangos de referencia solo lo hace un ADMIN
                    .requestMatchers("/api/test-types/**").hasRole("ADMIN")

                    // Todo lo demás requiere estar autenticado
                    .anyRequest().authenticated()
            )

            // Nuestro filtro se ejecuta ANTES del de usuario/contraseña:
            // así el token ya ha autenticado antes de que Spring busque credenciales
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt para hashear contraseñas. Es lento a propósito: dificulta
     * los ataques por fuerza bruta. Y añade "sal" automáticamente,
     * así dos usuarios con la misma contraseña tienen hashes distintos.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * El AuthenticationManager que usará el login.
     * Spring lo arma solo a partir del UserDetailsService y el PasswordEncoder.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}