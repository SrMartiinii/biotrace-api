package com.biotrace.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Comprueba que el contexto de Spring arranca sin errores.
 *
 * Más útil de lo que parece: detecta beans mal configurados,
 * dependencias circulares o propiedades que faltan, antes de desplegar.
 */
@SpringBootTest
@ActiveProfiles("test")     // Usa application-test.properties (H2 en memoria)
class BiotraceApiApplicationTests {

    @Test
    void contextLoads() {
    }
}