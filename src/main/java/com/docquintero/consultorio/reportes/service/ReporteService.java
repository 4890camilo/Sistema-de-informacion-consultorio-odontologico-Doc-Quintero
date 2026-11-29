package com.docquintero.consultorio.reportes.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.citas.model.EstadoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.model.Prestacion;
import com.docquintero.consultorio.historiaclinica.repo.PlanTratamientoRepository;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.reportes.model.ReporteSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReporteService {

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired
    private CitaRepository citaRepo;

    @Autowired
    private PlanTratamientoRepository planRepo;

    public ReporteSummary obtenerResumen(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = Reloj.hoy();
        LocalDate d = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate h = hasta != null ? hasta : hoy;
        if (h.isBefore(d)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
        }
        LocalDateTime inicio = d.atStartOfDay();
        LocalDateTime fin = h.plusDays(1).atStartOfDay();

        List<Cita> citas = citaRepo.findByFechaHoraBetween(inicio, fin);
        long atendidas = citas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count();
        long anuladas = citas.stream().filter(c -> c.getEstado() == EstadoCita.ANULADA).count();
        long noAsistio = citas.stream().filter(c -> c.getEstado() == EstadoCita.NO_ASISTIO).count();

        long procedimientos = 0;
        double ingresos = 0;
        for (PlanTratamiento plan : planRepo.findConPrestacionesRealizadasEntre(inicio, fin)) {
            for (Prestacion p : plan.getPrestaciones()) {
                if (Prestacion.REALIZADA.equals(p.getEstado()) && p.getFechaRealizacion() != null
                        && !p.getFechaRealizacion().isBefore(inicio) && p.getFechaRealizacion().isBefore(fin)) {
                    procedimientos++;
                    ingresos += p.getValorCobrado() != null ? p.getValorCobrado() : 0;
                }
            }
        }

        return ReporteSummary.builder()
                .desde(d)
                .hasta(h)
                .totalPacientes(pacienteRepo.count())
                .totalCitas(citas.size())
                .citasCompletadas(atendidas)
                .citasCanceladas(anuladas + noAsistio)
                .citasNoAsistio(noAsistio)
                .procedimientosRealizados(procedimientos)
                .ingresosProcedimientos(Math.round(ingresos * 100.0) / 100.0)
                .build();
    }
}
