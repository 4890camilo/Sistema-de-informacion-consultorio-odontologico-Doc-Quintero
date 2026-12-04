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

    private final List<String> citasCreadasIds = java.util.Collections.synchronizedList(new ArrayList<>());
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
    @DisplayName("CP-CIT-05: 5 intentos simultáneos de cita en un horario ocupado son rechazados y solo queda la cita original")
    void testCincoIntentosDeDuplicidadRechazados() throws Exception {

        CitaResponse guardada = citaService.crear(new CitaRequest(
                "paciente_carlos", ODONTOLOGO_TEST, FECHA_BASE, 30, 30, TipoCita.CONSULTA_GENERAL, "Cita base", "", false));
        assertNotNull(guardada.id());
        citasCreadasIds.add(guardada.id());

        List<CitaRequest> intentos = List.of(
                new CitaRequest("paciente_maria", ODONTOLOGO_TEST, FECHA_BASE, 30, 30, TipoCita.CONSULTA_GENERAL, "Intento 1", "", false),
                new CitaRequest("paciente_juan", ODONTOLOGO_TEST, FECHA_BASE.plusMinutes(15), 30, 30, TipoCita.ORTODONCIA, "Intento 2", "", false),
                new CitaRequest("paciente_laura", ODONTOLOGO_TEST, FECHA_BASE.plusMinutes(25), 30, 30, TipoCita.ENDODONCIA, "Intento 3", "", false),
                new CitaRequest("paciente_pedro", ODONTOLOGO_TEST, FECHA_BASE.minusMinutes(15), 30, 30, TipoCita.ESTETICA, "Intento 4", "", false),
                new CitaRequest("paciente_andres", ODONTOLOGO_TEST, FECHA_BASE, 45, 45, TipoCita.CIRUGIA, "Intento 5", "", false));

        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(intentos.size());
        java.util.concurrent.CountDownLatch salida = new java.util.concurrent.CountDownLatch(1);
        List<java.util.concurrent.Future<String>> resultados = new ArrayList<>();
        try {
            for (CitaRequest intento : intentos) {
                resultados.add(pool.submit(() -> {
                    salida.await();
                    try {
                        CitaResponse aceptada = citaService.crear(intento);
                        citasCreadasIds.add(aceptada.id());
                        return "ACEPTADA";
                    } catch (IllegalArgumentException e) {
                        return e.getMessage();
                    }
                }));
            }
            salida.countDown();
            for (int i = 0; i < resultados.size(); i++) {
                String r = resultados.get(i).get(30, java.util.concurrent.TimeUnit.SECONDS);
                assertTrue(r.contains("Conflicto de horario"), "Intento " + (i + 1) + " debió ser rechazado, fue: " + r);
                System.out.println("[INTENTO " + (i + 1) + " RECHAZADO]: " + r);
            }
        } finally {
            pool.shutdownNow();
        }

        long activas = citaRepository.findByFechaHoraBetween(FECHA_BASE.minusHours(1), FECHA_BASE.plusHours(1)).stream()
                .filter(c -> ODONTOLOGO_TEST.equals(c.getOdontologoId()))
                .count();
        assertEquals(1, activas);
    }
}
