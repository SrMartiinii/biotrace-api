package com.biotrace.api.dto;

import com.biotrace.api.model.Role;

/** Respuesta tras un login o registro correcto. */
public record AuthResponse(
        String token,
        String username,
        String fullName,
        Role role
) {}