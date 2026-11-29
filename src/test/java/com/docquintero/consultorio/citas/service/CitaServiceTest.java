package com.docquintero.consultorio.citas.service;

import com.docquintero.consultorio.citas.dto.CitaRequest;
import com.docquintero.consultorio.citas.dto.CitaResponse;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.citas.model.EstadoCita;
import com.docquintero.consultorio.citas.model.TipoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository repo;

    @Mock
    private PacienteRepository pacienteRepo;

    @InjectMocks
    private CitaService service;

    private Cita cita;
    private Paciente paciente;

    @BeforeEach
    void setUp() {
        cita = Cita.builder()
                .id("cita1")
                .pacienteId("pac1")
                .odontologoId("odo1")
                .fechaHora(LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0))
                .duracionMinutos(30)
                .duracionBloque(30)
                .tipo(TipoCita.CONSULTA_GENERAL)
                .estado(EstadoCita.RESERVADA)
                .build();

        paciente = Paciente.builder()
                .id("pac1")
                .firstName("Carlos")
                .lastName("Ramirez")
                .phone("3001234567")
                .identificationNumber("10203040")
                .build();
    }

    @Test
    void testListarTodas() {
        when(repo.findAll()).thenReturn(List.of(cita));
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        List<CitaResponse> result = service.listarTodas();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Carlos Ramirez", result.get(0).patientName());
    }

    @Test
    void testObtenerPorIdExitoso() {
        when(repo.findById("cita1")).thenReturn(Optional.of(cita));
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        CitaResponse result = service.obtenerPorId("cita1");

        assertNotNull(result);
        assertEquals("cita1", result.id());
    }

    @Test
    void testObtenerPorIdNoExiste() {
        when(repo.findById("none")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.obtenerPorId("none"));
    }

    @Test
    void testCrearCita() {
        when(repo.findByFechaHoraBetween(any(), any())).thenReturn(List.of());
        when(repo.save(any(Cita.class))).thenReturn(cita);
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        CitaRequest request = new CitaRequest(
                "pac1", "odo1", cita.getFechaHora(),
                30, 30, TipoCita.CONSULTA_GENERAL, "Notas", "Comentario", false
        );

        CitaResponse response = service.crear(request);

        assertNotNull(response);
        assertEquals("pac1", response.pacienteId());
        verify(repo, times(1)).save(any(Cita.class));
    }

    @Test
    void testCrearCitaConflictoHorario() {

        when(repo.findByFechaHoraBetween(any(), any())).thenReturn(List.of(cita));

        CitaRequest intentoDuplicado = new CitaRequest(
                "pac2", "odo1", cita.getFechaHora().plusMinutes(15),
                30, 30, TipoCita.CONSULTA_GENERAL, "Notas", "Comentario", false
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.crear(intentoDuplicado));
        assertTrue(ex.getMessage().contains("Conflicto de horario"));
        verify(repo, never()).save(any(Cita.class));
    }

    @Test
    void testCrearCitaFechaPasada() {
        CitaRequest requestPasado = new CitaRequest(
                "pac1", "odo1", LocalDateTime.now().minusDays(1),
                30, 30, TipoCita.CONSULTA_GENERAL, "Notas", "Comentario", false
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.crear(requestPasado));
        assertTrue(ex.getMessage().contains("No se permite agendar citas en fechas u horas anteriores a la actual"));
        verify(repo, never()).save(any(Cita.class));
    }

    @Test
    void testReprogramarExitoso() {
        when(repo.findById("cita1")).thenReturn(Optional.of(cita));
        when(repo.save(any(Cita.class))).thenReturn(cita);
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        LocalDateTime nuevaFecha = LocalDateTime.now().plusDays(5);
        CitaResponse response = service.reprogramar("cita1", nuevaFecha);

        assertNotNull(response);
        assertEquals(EstadoCita.REPROGRAMADA, cita.getEstado());
        verify(repo, times(1)).save(cita);
    }

    @Test
    void testReprogramarFechaPasada() {
        LocalDateTime fechaPasada = LocalDateTime.now().minusDays(2);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.reprogramar("cita1", fechaPasada));
        assertTrue(ex.getMessage().contains("No se permite reprogramar citas a fechas u horas anteriores a la actual"));
        verify(repo, never()).save(any(Cita.class));
    }

    @Test
    void testCambiarEstadoExitoso() {
        when(repo.findById("cita1")).thenReturn(Optional.of(cita));
        when(repo.save(any(Cita.class))).thenReturn(cita);
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        com.docquintero.consultorio.citas.dto.CitaEstadoRequest estadoReq =
                new com.docquintero.consultorio.citas.dto.CitaEstadoRequest(EstadoCita.CONFIRMADA, "Confirmacion telefonica");

        CitaResponse response = service.cambiarEstado("cita1", estadoReq);

        assertNotNull(response);
        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());
        verify(repo, times(1)).save(cita);
    }

    @Test
    void testCancelarCitaExitoso() {
        when(repo.findById("cita1")).thenReturn(Optional.of(cita));
        when(repo.save(any(Cita.class))).thenReturn(cita);

        service.cancelar("cita1");

        assertEquals(EstadoCita.ANULADA, cita.getEstado());
        verify(repo, times(1)).save(cita);
    }

    @Test
    void testActualizarCitaExitoso() {
        when(repo.findById("cita1")).thenReturn(Optional.of(cita));
        when(repo.save(any(Cita.class))).thenReturn(cita);
        when(pacienteRepo.findById("pac1")).thenReturn(Optional.of(paciente));

        CitaRequest updateReq = new CitaRequest(
                "pac1", "odo2", cita.getFechaHora().plusHours(1),
                45, 45, TipoCita.CONSULTA_GENERAL, "Notas editadas", "Comentario editado", true
        );

        CitaResponse response = service.actualizar("cita1", updateReq);

        assertNotNull(response);
        assertEquals("odo2", cita.getOdontologoId());
        assertEquals(45, cita.getDuracionMinutos());
        verify(repo, times(1)).save(cita);
    }
}
