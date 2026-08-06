package com.biotrace.api.repository;

import com.biotrace.api.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de pacientes.
 *
 * Al extender JpaRepository ya vienen gratis save(), findById(),
 * findAll(), deleteById(), count()... sin escribir una línea.
 * Los tipos genéricos son <Entidad, TipoDeSuClavePrimaria>.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Spring Data lee el NOMBRE del método y genera la consulta SQL solo.
    // "findBy" + "MedicalRecordNumber" → WHERE medical_record_number = ?
    // Devuelve Optional porque puede no existir: obliga a tratar el caso vacío
    // en vez de arriesgar un NullPointerException.
    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);
}