package com.docquintero.consultorio.citas;

import com.docquintero.consultorio.citas.dto.CitaRequest;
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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CitaConcurrenciaIntegrationTest {

    private static final String ODONTOLOGO = "odo_concurrencia_test";
    private static final int HILOS = 10;

    @Autowired private CitaService citaService;
    @Autowired private CitaRepository citaRepository;
    @Autowired private PacienteRepository pacienteRepository;

    private final List<String> pacientes = new ArrayList<>();

    private final LocalDateTime hora = LocalDate.now().plusDays(7)
            .with(TemporalAdjusters.next(DayOfWeek.THURSDAY)).atTime(10, 0);

    @BeforeEach
    void setUp() {
        limpiar();
        for (int i = 0; i < HILOS; i++) {
            String id = "pac_concurrencia_" + i;
            pacienteRepository.save(Paciente.builder().id(id).firstName("Paciente").lastName(String.valueOf(i))
                    .identificationNumber("CONC-" + i).build());
            pacientes.add(id);
        }
    }

    @AfterEach
    void limpiar() {
        citaRepository.findAll().stream().filter(c -> ODONTOLOGO.equals(c.getOdontologoId()))
                .forEach(c -> citaRepository.deleteById(c.getId()));
        pacientes.forEach(pacienteRepository::deleteById);
        pacientes.clear();
    }

    @Test
    @DisplayName("10 solicitudes simultáneas para la misma hora: solo una queda agendada")
    void soloUnaCitaGanaLaCarrera() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        AtomicInteger exitos = new AtomicInteger();
        AtomicInteger conflictos = new AtomicInteger();
        List<Future<?>> tareas = new ArrayList<>();

        for (String paciente : pacientes) {
            tareas.add(pool.submit(() -> {
                salida.await();
                try {
                    citaService.crear(new CitaRequest(paciente, ODONTOLOGO, hora, 30, 30,
                            TipoCita.CONSULTA_GENERAL, "Concurrencia", "", false));
                    exitos.incrementAndGet();
                } catch (IllegalArgumentException e) {
                    if (e.getMessage().contains("Conflicto de horario")) conflictos.incrementAndGet();
                    else throw e;
                }
                return null;
            }));
        }
        salida.countDown();
        for (Future<?> t : tareas) t.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(1, exitos.get(), "Solo una solicitud debe lograr agendar");
        assertEquals(HILOS - 1, conflictos.get(), "Las demás deben rechazarse por conflicto de horario");
        long guardadas = citaRepository.findAll().stream()
                .filter(c -> ODONTOLOGO.equals(c.getOdontologoId()) && hora.equals(c.getFechaHora())).count();
        assertEquals(1, guardadas, "En la base debe quedar una sola cita a esa hora");
    }
}
