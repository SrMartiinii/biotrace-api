package com.biotrace.api.config;

import com.biotrace.api.model.AlertStatus;
import com.biotrace.api.model.Patient;
import com.biotrace.api.model.Role;
import com.biotrace.api.model.TestType;
import com.biotrace.api.model.User;
import com.biotrace.api.repository.AlertRepository;
import com.biotrace.api.repository.PatientRepository;
import com.biotrace.api.repository.TestTypeRepository;
import com.biotrace.api.repository.UserRepository;
import com.biotrace.api.service.AlertService;
import com.biotrace.api.service.LabResultService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga datos de ejemplo para la demo pública.
 *
 * Solo se activa con el perfil "demo" (SPRING_PROFILES_ACTIVE=demo)
 * y solo si la base de datos está vacía: nunca toca datos reales.
 *
 * Los resultados se registran a través de LabResultService, igual que
 * los de verdad, así que las alertas las genera la lógica real de la API.
 *
 * Cuentas de demo (contraseña de las dos: demo1234):
 *   admin      -> ADMIN (gestiona pacientes y rangos)
 *   enfermera  -> STAFF (revisa alertas)
 */
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    private static final String DEMO_PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final TestTypeRepository testTypeRepository;
    private final PatientRepository patientRepository;
    private final AlertRepository alertRepository;
    private final LabResultService labResultService;
    private final AlertService alertService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Perfil demo: la base de datos ya tiene datos, no se carga nada");
            return;
        }

        createUser("admin", "Admin Demo", Role.ADMIN);
        createUser("enfermera", "Laura Puig", Role.STAFF);

        // Rangos de adulto orientativos. criticalMin/Max = valores de pánico
        Map<String, TestType> tests = new HashMap<>();
        tests.put("K", createTestType("K", "Potasio sérico", "mmol/L", "3.5", "5.1", "2.5", "6.5"));
        tests.put("NA", createTestType("NA", "Sodio sérico", "mmol/L", "135", "145", "120", "160"));
        tests.put("GLU", createTestType("GLU", "Glucosa", "mg/dL", "70", "110", "40", "500"));
        tests.put("HB", createTestType("HB", "Hemoglobina", "g/dL", "12", "17.5", "7", "20"));
        tests.put("CREA", createTestType("CREA", "Creatinina", "mg/dL", "0.6", "1.3", null, "5"));
        tests.put("INR", createTestType("INR", "INR", "ratio", "0.8", "1.2", null, "5"));

        Patient marta = createPatient("NHC-104233", "Marta Vidal Serra", LocalDate.of(1958, 3, 14));
        Patient jordi = createPatient("NHC-104871", "Jordi Ferrer Bosch", LocalDate.of(1971, 11, 2));
        Patient ana = createPatient("NHC-105102", "Ana López Ruiz", LocalDate.of(1989, 6, 27));
        Patient pere = createPatient("NHC-105390", "Pere Casals Mir", LocalDate.of(1944, 1, 9));
        Patient lucia = createPatient("NHC-105614", "Lucía Gómez Navarro", LocalDate.of(2001, 9, 30));

        LocalDateTime now = LocalDateTime.now();

        // Mezcla de valores normales, alterados y críticos de la última noche
        result(marta, tests.get("K"), "7.1", now.minusMinutes(12));      // crítico alto
        result(marta, tests.get("CREA"), "2.4", now.minusMinutes(12));   // alto
        result(jordi, tests.get("GLU"), "34", now.minusMinutes(25));     // crítico bajo
        result(jordi, tests.get("NA"), "138", now.minusMinutes(25));     // normal
        result(ana, tests.get("HB"), "6.4", now.minusMinutes(40));       // crítico bajo
        result(ana, tests.get("K"), "4.2", now.minusMinutes(40));        // normal
        result(pere, tests.get("INR"), "3.1", now.minusHours(1));        // alto
        result(pere, tests.get("NA"), "131", now.minusHours(1));         // bajo
        result(lucia, tests.get("GLU"), "92", now.minusHours(2));        // normal
        result(lucia, tests.get("HB"), "13.4", now.minusHours(2));       // normal

        // Ya atendidas: para que el histórico tampoco salga vacío
        long reviewed = result(pere, tests.get("K"), "2.3", now.minusHours(6));    // crítico, revisada
        long dismissed = result(jordi, tests.get("K"), "6.9", now.minusHours(8));  // muestra hemolizada
        markAlert(reviewed, AlertStatus.REVIEWED);
        markAlert(dismissed, AlertStatus.DISMISSED);

        log.info("Perfil demo: datos de ejemplo cargados ({} alertas pendientes)",
                alertRepository.countByStatus(AlertStatus.PENDING));
    }

    private void createUser(String username, String fullName, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        user.setFullName(fullName);
        user.setRole(role);
        userRepository.save(user);
    }

    private TestType createTestType(String code, String name, String unit,
                                    String refMin, String refMax,
                                    String critMin, String critMax) {
        TestType type = new TestType();
        type.setCode(code);
        type.setName(name);
        type.setUnit(unit);
        type.setReferenceMin(new BigDecimal(refMin));
        type.setReferenceMax(new BigDecimal(refMax));
        type.setCriticalMin(critMin == null ? null : new BigDecimal(critMin));
        type.setCriticalMax(critMax == null ? null : new BigDecimal(critMax));
        return testTypeRepository.save(type);
    }

    private Patient createPatient(String nhc, String fullName, LocalDate birthDate) {
        Patient patient = new Patient();
        patient.setMedicalRecordNumber(nhc);
        patient.setFullName(fullName);
        patient.setBirthDate(birthDate);
        return patientRepository.save(patient);
    }

    /** Registra el resultado por el flujo real y devuelve su id. */
    private long result(Patient patient, TestType type, String value, LocalDateTime measuredAt) {
        return labResultService
                .register(patient.getId(), type.getId(), new BigDecimal(value), measuredAt)
                .getId();
    }

    /** Marca como atendida la alerta generada por un resultado concreto. */
    private void markAlert(long labResultId, AlertStatus status) {
        alertRepository.findAll().stream()
                .filter(alert -> alert.getLabResult().getId().equals(labResultId))
                .findFirst()
                .ifPresent(alert -> alertService.review(alert.getId(), status));
    }
}
