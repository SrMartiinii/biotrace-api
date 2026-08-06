package com.biotrace.api.service;

import com.biotrace.api.model.*;
import com.biotrace.api.repository.AlertRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests de la lógica de detección de alertas.
 *
 * Son tests unitarios: no arrancan Spring ni tocan la base de datos.
 * El repositorio se sustituye por un mock, así que se prueba únicamente
 * la decisión clínica (¿este valor merece alerta y de qué gravedad?),
 * que es lo que de verdad importa que no se rompa.
 */
@ExtendWith(MockitoExtension.class)     // Activa Mockito en JUnit 5
class AlertServiceTest {

    @Mock                               // Repositorio falso: no toca MySQL
    private AlertRepository alertRepository;

    @InjectMocks                        // Crea el servicio con el mock dentro
    private AlertService alertService;

    private TestType potassium;

    /**
     * Se ejecuta antes de cada test. Prepara un tipo de prueba realista:
     * potasio sérico, con rango normal 3.5–5.1 y críticos en 2.5 y 6.5.
     */
    @BeforeEach
    void setUp() {
        potassium = new TestType();
        potassium.setId(1L);
        potassium.setCode("K");
        potassium.setName("Potasio sérico");
        potassium.setUnit("mmol/L");
        potassium.setReferenceMin(new BigDecimal("3.5"));
        potassium.setReferenceMax(new BigDecimal("5.1"));
        potassium.setCriticalMin(new BigDecimal("2.5"));
        potassium.setCriticalMax(new BigDecimal("6.5"));
    }

    /**
     * Crea un resultado de laboratorio con el valor indicado.
     * Método auxiliar para no repetir esta construcción en cada test.
     */
    private LabResult resultWithValue(String value) {
        LabResult result = new LabResult();
        result.setId(1L);
        result.setTestType(potassium);
        result.setValue(new BigDecimal(value));
        result.setMeasuredAt(LocalDateTime.now());
        return result;
    }

    @Test
    @DisplayName("Un valor dentro del rango de referencia no genera alerta")
    void normalValueGeneratesNoAlert() {
        // 4.2 está entre 3.5 y 5.1: es normal
        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("4.2"));

        assertThat(alert).isEmpty();
        // Verificamos además que ni siquiera intentó guardar nada
        verify(alertRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un valor por encima del máximo de referencia genera alerta HIGH")
    void highValueGeneratesHighAlert() {
        // when(): cuando alguien llame a save(), devuelve el mismo objeto recibido.
        // Sin esto el mock devolvería null y el test fallaría por NullPointerException
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // 5.8 supera 5.1 pero no llega a 6.5
        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("5.8"));

        assertThat(alert).isPresent();
        assertThat(alert.get().getSeverity()).isEqualTo(AlertSeverity.HIGH);
        assertThat(alert.get().getStatus()).isEqualTo(AlertStatus.PENDING);
    }

    @Test
    @DisplayName("Un valor por debajo del mínimo de referencia genera alerta LOW")
    void lowValueGeneratesLowAlert() {
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("3.1"));

        assertThat(alert).isPresent();
        assertThat(alert.get().getSeverity()).isEqualTo(AlertSeverity.LOW);
    }

    @Test
    @DisplayName("Un valor por encima del máximo crítico genera alerta CRITICAL")
    void criticalHighValueGeneratesCriticalAlert() {
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // 7.2 supera el crítico de 6.5: riesgo vital
        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("7.2"));

        assertThat(alert).isPresent();
        assertThat(alert.get().getSeverity()).isEqualTo(AlertSeverity.CRITICAL);
    }

    @Test
    @DisplayName("Un valor por debajo del mínimo crítico genera alerta CRITICAL")
    void criticalLowValueGeneratesCriticalAlert() {
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("2.1"));

        assertThat(alert).isPresent();
        assertThat(alert.get().getSeverity()).isEqualTo(AlertSeverity.CRITICAL);
    }

    @Test
    @DisplayName("Los valores límite del rango de referencia se consideran normales")
    void boundaryValuesAreNormal() {
        // Los extremos exactos (3.5 y 5.1) están DENTRO del rango.
        // Este test protege contra el clásico error de "off-by-one":
        // usar < en vez de <= o al revés.
        assertThat(alertService.evaluateResult(resultWithValue("3.5"))).isEmpty();
        assertThat(alertService.evaluateResult(resultWithValue("5.1"))).isEmpty();
    }

    @Test
    @DisplayName("Sin umbrales críticos definidos, solo se evalúa el rango de referencia")
    void withoutCriticalThresholdsOnlyReferenceRangeApplies() {
        when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        // No toda prueba tiene definido un valor crítico: deben poder ser null
        potassium.setCriticalMin(null);
        potassium.setCriticalMax(null);

        Optional<Alert> alert = alertService.evaluateResult(resultWithValue("9.9"));

        // Aunque el valor sea altísimo, sin umbral crítico definido es solo HIGH
        assertThat(alert).isPresent();
        assertThat(alert.get().getSeverity()).isEqualTo(AlertSeverity.HIGH);
    }
}