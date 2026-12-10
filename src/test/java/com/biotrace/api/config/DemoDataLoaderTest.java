package com.biotrace.api.config;

import com.biotrace.api.model.AlertStatus;
import com.biotrace.api.repository.AlertRepository;
import com.biotrace.api.repository.PatientRepository;
import com.biotrace.api.repository.TestTypeRepository;
import com.biotrace.api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Arranca la app con el perfil "demo" sobre H2 y comprueba que los datos
 * de ejemplo se cargan y que las alertas las genera la lógica real.
 * Usa su propia base en memoria para no mezclarse con otros tests.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demodb;MODE=MySQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles({"test", "demo"})
class DemoDataLoaderTest {

    @Autowired private DemoDataLoader loader;
    @Autowired private UserRepository userRepository;
    @Autowired private TestTypeRepository testTypeRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private AlertRepository alertRepository;

    @Test
    @DisplayName("Carga usuarios, pruebas, pacientes y alertas de demo")
    void loadsDemoData() {
        assertThat(userRepository.count()).isEqualTo(2);
        assertThat(testTypeRepository.count()).isEqualTo(6);
        assertThat(patientRepository.count()).isEqualTo(5);

        // 6 resultados alterados pendientes + 2 ya atendidos
        assertThat(alertRepository.countByStatus(AlertStatus.PENDING)).isEqualTo(6);
        assertThat(alertRepository.countByStatus(AlertStatus.REVIEWED)).isEqualTo(1);
        assertThat(alertRepository.countByStatus(AlertStatus.DISMISSED)).isEqualTo(1);
    }

    @Test
    @DisplayName("Si ya hay datos, no vuelve a cargar nada")
    void doesNotDuplicate() {
        long alertsBefore = alertRepository.count();
        loader.run();
        assertThat(userRepository.count()).isEqualTo(2);
        assertThat(alertRepository.count()).isEqualTo(alertsBefore);
    }
}
