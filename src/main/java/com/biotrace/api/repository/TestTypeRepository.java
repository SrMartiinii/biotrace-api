package com.biotrace.api.repository;

import com.biotrace.api.model.TestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a datos de los tipos de prueba y sus rangos de referencia.
 */
@Repository
public interface TestTypeRepository extends JpaRepository<TestType, Long> {

    // Busca por el código corto de la prueba ("K", "HGB"...)
    Optional<TestType> findByCode(String code);
}