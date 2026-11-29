package com.docquintero.consultorio.reportes.service;

import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.citas.model.EstadoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.model.Prestacion;
import com.docquintero.consultorio.historiaclinica.repo.PlanTratamientoRepository;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.reportes.model.ReporteSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private PacienteRepository pacienteRepo;

    @Mock
    private CitaRepository citaRepo;

    @Mock
    private PlanTratamientoRepository planRepo;

    @InjectMocks
    private ReporteService reporteService;

    private static final LocalDate DESDE = LocalDate.of(2026, 10, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 10, 31);

    @Test
    void cuentaSoloCitasAtendidasComoCompletadas() {
        when(pacienteRepo.count()).thenReturn(10L);
        when(citaRepo.findByFechaHoraBetween(DESDE.atStartOfDay(), HASTA.plusDays(1).atStartOfDay())).thenReturn(List.of(
                Cita.builder().estado(EstadoCita.ATENDIDA).build(),
                Cita.builder().estado(EstadoCita.CONFIRMADA).build(),
                Cita.builder().estado(EstadoCita.ANULADA).build(),
                Cita.builder().estado(EstadoCita.NO_ASISTIO).build()));
        when(planRepo.findConPrestacionesRealizadasEntre(any(), any())).thenReturn(List.of());

        ReporteSummary r = reporteService.obtenerResumen(DESDE, HASTA);

        assertEquals(10L, r.getTotalPacientes());
        assertEquals(4L, r.getTotalCitas());
        assertEquals(1L, r.getCitasCompletadas(), "CONFIRMADA no es una cita atendida");
        assertEquals(2L, r.getCitasCanceladas());
        assertEquals(1L, r.getCitasNoAsistio());
    }

    @Test
    void losIngresosSonLaSumaDeLosProcedimientosRealizadosEnElRango() {
        when(citaRepo.findByFechaHoraBetween(any(), any())).thenReturn(List.of());
        LocalDateTime dentro = LocalDateTime.of(2026, 10, 15, 10, 0);
        LocalDateTime fuera = LocalDateTime.of(2026, 11, 2, 10, 0);
        PlanTratamiento plan = PlanTratamiento.builder().prestaciones(List.of(
                Prestacion.builder().estado(Prestacion.REALIZADA).valorCobrado(108000.0).fechaRealizacion(dentro).build(),
                Prestacion.builder().estado(Prestacion.REALIZADA).valorCobrado(72000.0).fechaRealizacion(dentro).build(),
                Prestacion.builder().estado(Prestacion.REALIZADA).valorCobrado(500000.0).fechaRealizacion(fuera).build(),
                Prestacion.builder().estado(Prestacion.PENDIENTE).valor(90000.0).build())).build();
        when(planRepo.findConPrestacionesRealizadasEntre(any(), any())).thenReturn(List.of(plan));

        ReporteSummary r = reporteService.obtenerResumen(DESDE, HASTA);

        assertEquals(2L, r.getProcedimientosRealizados());
        assertEquals(180000.0, r.getIngresosProcedimientos(), 0.001);
    }

    @Test
    void rechazaRangoInvertido() {
        assertThrows(IllegalArgumentException.class, () -> reporteService.obtenerResumen(HASTA, DESDE));
        verifyNoInteractions(citaRepo, planRepo);
    }
}
