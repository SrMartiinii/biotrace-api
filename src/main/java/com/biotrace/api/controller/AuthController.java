package com.biotrace.api.controller;

import com.biotrace.api.dto.AuthResponse;
import com.biotrace.api.dto.LoginRequest;
import com.biotrace.api.dto.RegisterRequest;
import com.biotrace.api.model.User;
import com.biotrace.api.repository.UserRepository;
import com.biotrace.api.security.CustomUserDetailsService;
import com.biotrace.api.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de autenticación: registro y login.
 * Son las únicas rutas públicas de la API.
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

        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El usuario ya existe: " + request.username());
        }

        User user = new User();
        user.setUsername(request.username());
        // Nunca la contraseña en claro: se guarda el hash
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(request.role());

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
}