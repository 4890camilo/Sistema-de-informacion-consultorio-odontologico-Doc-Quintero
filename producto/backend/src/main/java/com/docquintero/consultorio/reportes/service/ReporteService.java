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
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.time.DayOfWeek;
import java.time.Duration;
import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.citas.model.HorarioAtencion;
import com.docquintero.consultorio.citas.service.HorarioService;

@Service
public class ReporteService {

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired
    private CitaRepository citaRepo;

    @Autowired
    private PlanTratamientoRepository planRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private HorarioService horarioService;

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

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoCita e : EstadoCita.values()) {
            long n = citas.stream().filter(c -> c.getEstado() == e).count();
            if (n > 0) porEstado.put(e.name(), n);
        }
        List<ReporteSummary.CitaDelReporte> listado = citas.stream()
                .sorted(Comparator.comparing((Cita c) -> c.getEstado() == null ? "" : c.getEstado().name())
                        .thenComparing(Cita::getFechaHora, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(c -> new ReporteSummary.CitaDelReporte(c.getId(), c.getFechaHora(), c.getPatientName(),
                        c.getOdontologoId(), c.getEstado() == null ? null : c.getEstado().name(), c.duracionEfectiva()))
                .toList();

        long disponibles = 0;
        if (usuarioRepo != null && horarioService != null) {
            for (Usuario odontologo : usuarioRepo.findByRolAndActiveTrue(Rol.ODONTOLOGO)) {
                List<HorarioAtencion.Franja> franjas = horarioService.franjasDe(odontologo.getId());
                for (LocalDate dia = d; !dia.isAfter(h); dia = dia.plusDays(1)) {
                    DayOfWeek dow = dia.getDayOfWeek();
                    for (HorarioAtencion.Franja f : franjas) {
                        if (f.getDia() == dow) {
                            disponibles += Duration.between(f.getInicio(), f.getFin()).toMinutes();
                        }
                    }
                }
            }
        }
        long ocupados = citas.stream().filter(c -> c.getEstado() != EstadoCita.ANULADA)
                .mapToLong(Cita::duracionEfectiva).sum();
        double porcentaje = disponibles > 0 ? Math.round(ocupados * 1000.0 / disponibles) / 10.0 : 0;

        return ReporteSummary.builder()
                .citasPorEstado(porEstado)
                .citas(listado)
                .minutosDisponibles(disponibles)
                .minutosOcupados(ocupados)
                .porcentajeOcupacion(porcentaje)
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
