package com.docquintero.consultorio.citas;

import com.docquintero.consultorio.citas.dto.CitaRequest;
import com.docquintero.consultorio.citas.dto.CitaResponse;
import com.docquintero.consultorio.citas.model.TipoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.citas.service.CitaService;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CitaDuplicidadIntegrationTest {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    private static final List<String> PACIENTES_TEST = List.of(
            "paciente_carlos", "paciente_maria", "paciente_juan", "paciente_laura", "paciente_pedro", "paciente_andres");

    private List<String> citasCreadasIds = new ArrayList<>();
    private final String ODONTOLOGO_TEST = "doc_quintero_test";

    private final LocalDateTime FECHA_BASE = LocalDate.now().plusDays(7)
            .with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.WEDNESDAY)).atTime(10, 0);

    @BeforeEach
    void setUp() {

        citaRepository.findAll().stream()
                .filter(c -> ODONTOLOGO_TEST.equals(c.getOdontologoId()))
                .forEach(c -> citaRepository.deleteById(c.getId()));
        PACIENTES_TEST.forEach(id -> pacienteRepository.save(Paciente.builder()
                .id(id).firstName(id).lastName("Prueba").identificationNumber("TEST-" + id).build()));
    }

    @AfterEach
    void tearDown() {
        citasCreadasIds.forEach(id -> {
            try { citaRepository.deleteById(id); } catch (Exception ignored) {}
        });
        PACIENTES_TEST.forEach(pacienteRepository::deleteById);
    }

    @Test
    @DisplayName("Ejecución de 5 intentos de duplicidad/colisión horaria rechazados por el sistema")
    void testCincoIntentosDeDuplicidadRechazados() {

        CitaRequest citaBase = new CitaRequest(
                "paciente_carlos", ODONTOLOGO_TEST, FECHA_BASE,
                30, 30, TipoCita.CONSULTA_GENERAL, "Cita base", "", false
        );
        CitaResponse guardada = citaService.crear(citaBase);
        assertNotNull(guardada.id());
        citasCreadasIds.add(guardada.id());

        CitaRequest intento1 = new CitaRequest(
                "paciente_maria", ODONTOLOGO_TEST, FECHA_BASE,
                30, 30, TipoCita.CONSULTA_GENERAL, "Intento 1", "", false
        );
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> citaService.crear(intento1));
        assertTrue(ex1.getMessage().contains("Conflicto de horario"), "Intento 1 debió ser rechazado por conflicto");
        System.out.println("[INTENTO 1 RECHAZADO]: " + ex1.getMessage());

        CitaRequest intento2 = new CitaRequest(
                "paciente_juan", ODONTOLOGO_TEST, FECHA_BASE.plusMinutes(15),
                30, 30, TipoCita.ORTODONCIA, "Intento 2", "", false
        );
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> citaService.crear(intento2));
        assertTrue(ex2.getMessage().contains("Conflicto de horario"), "Intento 2 debió ser rechazado por conflicto");
        System.out.println("[INTENTO 2 RECHAZADO]: " + ex2.getMessage());

        CitaRequest intento3 = new CitaRequest(
                "paciente_laura", ODONTOLOGO_TEST, FECHA_BASE.plusMinutes(25),
                30, 30, TipoCita.ENDODONCIA, "Intento 3", "", false
        );
        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class, () -> citaService.crear(intento3));
        assertTrue(ex3.getMessage().contains("Conflicto de horario"), "Intento 3 debió ser rechazado por conflicto");
        System.out.println("[INTENTO 3 RECHAZADO]: " + ex3.getMessage());

        CitaRequest intento4 = new CitaRequest(
                "paciente_pedro", ODONTOLOGO_TEST, FECHA_BASE.minusMinutes(15),
                30, 30, TipoCita.ESTETICA, "Intento 4", "", false
        );
        IllegalArgumentException ex4 = assertThrows(IllegalArgumentException.class, () -> citaService.crear(intento4));
        assertTrue(ex4.getMessage().contains("Conflicto de horario"), "Intento 4 debió ser rechazado por conflicto");
        System.out.println("[INTENTO 4 RECHAZADO]: " + ex4.getMessage());

        CitaRequest intento5 = new CitaRequest(
                "paciente_andres", ODONTOLOGO_TEST, FECHA_BASE,
                45, 45, TipoCita.CIRUGIA, "Intento 5", "", false
        );
        IllegalArgumentException ex5 = assertThrows(IllegalArgumentException.class, () -> citaService.crear(intento5));
        assertTrue(ex5.getMessage().contains("Conflicto de horario"), "Intento 5 debió ser rechazado por conflicto");
        System.out.println("[INTENTO 5 RECHAZADO]: " + ex5.getMessage());
    }
}
