package com.biotrace.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Usuario que accede a BioTrace.
 *
 * La contraseña NUNCA se guarda en claro: se almacena su hash BCrypt.
 * Aunque alguien vuelque la base de datos, no obtiene las contraseñas.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Hash BCrypt, no la contraseña. Ocupa 60 caracteres siempre
    @NotBlank
    @Column(nullable = false, length = 100)
    private String password;

    @NotBlank
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}