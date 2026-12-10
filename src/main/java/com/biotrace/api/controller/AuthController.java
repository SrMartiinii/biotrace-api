package com.biotrace.api.controller;

import com.biotrace.api.security.RegistrationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;

import com.biotrace.api.dto.AuthResponse;
import com.biotrace.api.dto.LoginRequest;
import com.biotrace.api.dto.RegisterRequest;
import com.biotrace.api.exception.DuplicateResourceException;
import com.biotrace.api.model.User;
import com.biotrace.api.repository.UserRepository;
import com.biotrace.api.security.CustomUserDetailsService;
import com.biotrace.api.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de autenticación: registro, login y consulta del usuario actual.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    /**
     * POST /api/auth/register — da de alta un usuario y devuelve su token.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {

        // 409 Conflict: el recurso ya existe, no es que no se encuentre
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("El usuario ya existe: " + request.username());
        }

        User user = new User();
        user.setUsername(request.username());
        // Nunca la contraseña en claro: se guarda el hash BCrypt
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        // El rol no se toma tal cual del body: ver RegistrationPolicy
        user.setRole(RegistrationPolicy.resolveRole(
                request.role(), SecurityContextHolder.getContext().getAuthentication()));

        userRepository.save(user);

        String token = jwtService.generateToken(
                userDetailsService.loadUserByUsername(user.getUsername()));

        return new AuthResponse(token, user.getUsername(), user.getFullName(), user.getRole());
    }

    /**
     * POST /api/auth/login — valida credenciales y devuelve un token.
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {

        // Aquí ocurre la comprobación real: Spring busca al usuario y
        // compara el hash. Si falla, lanza AuthenticationException (401)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        String token = jwtService.generateToken(
                userDetailsService.loadUserByUsername(user.getUsername()));

        return new AuthResponse(token, user.getUsername(), user.getFullName(), user.getRole());
    }

    /**
     * GET /api/auth/me — datos del usuario autenticado.
     *
     * El frontend lo necesita al recargar la página: tiene el token guardado,
     * pero no el nombre ni el rol, que solo venían en la respuesta del login.
     *
     * @AuthenticationPrincipal inyecta el usuario que el filtro JWT ya
     * colocó en el contexto de seguridad. Si la petición llegó hasta aquí,
     * está autenticada.
     */
    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // Sin token: el cliente ya tiene el suyo, solo pregunta quién es
        return new AuthResponse(null, user.getUsername(), user.getFullName(), user.getRole());
    }
}