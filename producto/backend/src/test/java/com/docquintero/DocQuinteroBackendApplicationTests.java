package com.docquintero;

import com.docquintero.consultorio.citas.controller.CitaController;
import com.docquintero.consultorio.citas.dto.CitaResponse;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.citas.model.EstadoCita;
import com.docquintero.consultorio.citas.model.TipoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.citas.service.CitaService;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DocQuinteroBackendApplicationTests {

    private static final String PACIENTE = "ctx-hu008-paciente";
    private static final String PACIENTE_SIN_CITAS = "ctx-hu008-sin-citas";

    @Autowired private ApplicationContext context;
    @Autowired private CitaService citaService;
    @Autowired private CitaRepository citaRepository;
    @Autowired private PacienteRepository pacienteRepository;

    @AfterEach
    void limpiar() {
        citaRepository.deleteAll(citaRepository.findByPacienteId(PACIENTE));
        pacienteRepository.deleteById(PACIENTE);
        pacienteRepository.deleteById(PACIENTE_SIN_CITAS);
    }

    @Test
    @DisplayName("CP-CIT-13: arranque de servicios y consulta de citas de un paciente (HU-008)")
    void contextLoads() {
        assertNotNull(context.getBean(CitaController.class), "el módulo de citas debe estar disponible");

        pacienteRepository.save(Paciente.builder().id(PACIENTE).identificationNumber("CTX-8001")
                .firstName("Paciente").lastName("Contexto").build());
        pacienteRepository.save(Paciente.builder().id(PACIENTE_SIN_CITAS).identificationNumber("CTX-8002")
                .firstName("Sin").lastName("Citas").build());
        LocalDateTime pasada = LocalDateTime.now().minusDays(20).withHour(9).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime proxima = LocalDateTime.now().plusDays(20).withHour(10).withMinute(0).withSecond(0).withNano(0);
        citaRepository.save(Cita.builder().pacienteId(PACIENTE).odontologoId("ctx-odo").fechaHora(pasada)
                .duracionBloque(30).tipo(TipoCita.CONSULTA_GENERAL).estado(EstadoCita.ATENDIDA).build());
        citaRepository.save(Cita.builder().pacienteId(PACIENTE).odontologoId("ctx-odo").fechaHora(proxima)
                .duracionBloque(30).tipo(TipoCita.CONSULTA_GENERAL).estado(EstadoCita.RESERVADA).build());

        List<CitaResponse> citas = citaService.listarPorPaciente(PACIENTE);
        assertEquals(2, citas.size());
        assertTrue(citas.stream().anyMatch(c -> c.fechaHora().equals(pasada) && c.estado() == EstadoCita.ATENDIDA));
        assertTrue(citas.stream().anyMatch(c -> c.fechaHora().equals(proxima) && c.estado() == EstadoCita.RESERVADA));

        assertTrue(citaService.listarPorPaciente(PACIENTE_SIN_CITAS).isEmpty());
    }
}
