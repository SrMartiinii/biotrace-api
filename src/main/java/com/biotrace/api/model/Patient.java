package com.biotrace.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Paciente al que pertenecen los resultados de laboratorio.
 * Modelo mínimo: BioTrace no pretende ser un sistema de historia clínica,
 * solo identificar de quién es cada resultado.
 */
@Entity                     // Le dice a JPA que esta clase se mapea a una tabla
@Table(name = "patients")   // Nombre de la tabla. Sin esto sería "patient"
@Getter                     // Lombok: genera todos los getters
@Setter                     // Lombok: genera todos los setters
@NoArgsConstructor          // Constructor vacío — JPA lo necesita obligatoriamente
@AllArgsConstructor         // Constructor con todos los campos, cómodo para tests
public class Patient {

    // Clave primaria. IDENTITY = delega el autoincremento a MySQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Número de historia clínica. Único: no puede haber dos pacientes con el mismo
    @NotBlank(message = "El NHC es obligatorio")
    @Column(name = "medical_record_number", nullable = false, unique = true, length = 20)
    private String medicalRecordNumber;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "birth_date")
    private LocalDate birthDate;
}