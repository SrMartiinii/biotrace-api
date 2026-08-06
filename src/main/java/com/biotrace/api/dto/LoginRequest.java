package com.biotrace.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciales de acceso. */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}