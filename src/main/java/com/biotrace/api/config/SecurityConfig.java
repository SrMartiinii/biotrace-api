package com.biotrace.api.config;

import com.biotrace.api.security.JwtAuthenticationEntryPoint;
import com.biotrace.api.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Habilita CORS usando el bean corsConfigurationSource de abajo
            .cors(Customizer.withDefaults())

            // CSRF protege formularios con sesión y cookies. En una API stateless
            // con JWT no aporta nada y rompería todas las peticiones.
            .csrf(csrf -> csrf.disable())

            // Sin sesiones de servidor: cada petición se autentica por su token
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Qué responder cuando la petición no está autenticada: 401, no 403
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))

            .authorizeHttpRequests(auth -> auth
                    // Solo login y registro son públicos. /api/auth/me requiere token
                    .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()

                    // Configurar rangos de referencia solo lo hace un ADMIN
                    .requestMatchers("/api/test-types/**").hasRole("ADMIN")

                    .anyRequest().authenticated()
            )

            // Nuestro filtro se ejecuta ANTES del de usuario/contraseña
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

    /**
     * Configuración CORS: permite que el frontend, servido desde otro origen
     * (otro puerto), pueda llamar a la API.
     *
     * Sin esto el navegador bloquea las peticiones antes de que salgan —
     * es una restricción del navegador, no del servidor. Postman no la aplica,
     * por eso funciona ahí y falla desde React.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${biotrace.cors.allowed-origins}") String[] allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();

        // Orígenes permitidos: vienen de biotrace.cors.allowed-origins
        // (variable CORS_ORIGINS). En local, los puertos de Vite; en producción,
        // el dominio real del frontend. Nunca "*"
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        // Permite que el navegador lea la cabecera Authorization en las respuestas
        config.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}