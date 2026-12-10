package com.biotrace.api.dto;

import com.biotrace.api.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos de alta de un usuario. */
public record RegisterRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "El nombre es obligatorio")
        String fullName,

        // Opcional: solo lo respeta un ADMIN con sesión (ver RegistrationPolicy)
        Role role
) {}