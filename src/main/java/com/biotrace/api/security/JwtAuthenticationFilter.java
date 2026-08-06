package com.biotrace.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta en CADA petición: busca un token en la cabecera
 * Authorization y, si es válido, marca al usuario como autenticado.
 *
 * Extiende OncePerRequestFilter para garantizar una sola ejecución por
 * petición (sin esto, un forward interno lo dispararía varias veces).
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

@Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
                
        String authHeader = request.getHeader("Authorization");

        // Sin cabecera o mal formada: seguimos sin autenticar.
        // No es un error: puede ser una ruta pública como /api/auth/login
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);     // Quita el "Bearer "

        try {
            String username = jwtService.extractUsername(token);

            // Solo autenticamos si aún no lo está en este contexto
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                var userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(token, userDetails)) {
                    var authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // A partir de aquí Spring considera autenticada la petición
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token inválido: dejamos pasar sin autenticar.
            // SecurityConfig decidirá si esa ruta necesitaba autenticación (401)
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}