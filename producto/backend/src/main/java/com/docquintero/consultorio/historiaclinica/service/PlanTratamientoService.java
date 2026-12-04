package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.historiaclinica.dto.PlanTratamientoRequest;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.model.Prestacion;
import com.docquintero.consultorio.historiaclinica.repo.PlanTratamientoRepository;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PlanTratamientoService {

    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            PlanTratamiento.BORRADOR, Set.of(PlanTratamiento.ACEPTADO, PlanTratamiento.CANCELADO),
            PlanTratamiento.ACEPTADO, Set.of(PlanTratamiento.FINALIZADO, PlanTratamiento.CANCELADO),
            PlanTratamiento.FINALIZADO, Set.of(),
            PlanTratamiento.CANCELADO, Set.of());

    @Autowired
    private PlanTratamientoRepository repo;

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired(required = false)
    private ResumenHistoriaService resumen;

    private PlanTratamiento guardar(PlanTratamiento plan) {
        PlanTratamiento guardado = repo.save(plan);
        if (resumen != null) resumen.actualizarPlan(guardado.getPacienteId());
        return guardado;
    }

    public PlanTratamiento crear(PlanTratamientoRequest request) {
        if (!pacienteRepo.existsById(request.pacienteId())) {
            throw new IllegalArgumentException("El paciente indicado no existe.");
        }
        List<Prestacion> prestaciones = new ArrayList<>();
        double subtotal = 0;
        for (PlanTratamientoRequest.PrestacionRequest p : request.prestaciones()) {
            prestaciones.add(Prestacion.builder()
                    .codigo(p.codigo())
                    .nombre(p.nombre().trim())
                    .piezaDental(p.piezaDental())
                    .valor(p.valor())
                    .observaciones(p.observaciones())
                    .estado(Prestacion.PENDIENTE)
                    .build());
            subtotal += p.valor();
        }
        double descuento = request.descuento() != null ? request.descuento() : 0;
        if (descuento > subtotal) {
            throw new IllegalArgumentException("El descuento no puede ser mayor que el valor del plan.");
        }

        LocalDateTime ahora = Reloj.ahora();
        PlanTratamiento plan = PlanTratamiento.builder()
                .pacienteId(request.pacienteId())
                .profesionalId(usuarioActualId())
                .profesionalEmail(usuarioActualEmail())
                .nombre(request.nombre().trim())
                .prestaciones(prestaciones)
                .presupuestoTotal(subtotal)
                .descuento(descuento)
                .totalFinal(subtotal - descuento)
                .estado(PlanTratamiento.BORRADOR)
                .createdAt(ahora)
                .updatedAt(ahora)
                .build();
        return guardar(plan);
    }

    public List<PlanTratamiento> listarPorPaciente(String pacienteId) {
        return repo.findByPacienteIdOrderByCreatedAtDesc(pacienteId);
    }

    public PlanTratamiento obtener(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan de tratamiento no encontrado"));
    }

    public PlanTratamiento cambiarEstado(String id, String nuevoEstado) {
        PlanTratamiento plan = obtener(id);
        String destino = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase();
        if (!TRANSICIONES.getOrDefault(plan.getEstado(), Set.of()).contains(destino)) {
            throw new IllegalArgumentException("No se puede pasar el plan de " + plan.getEstado() + " a " + destino + ".");
        }
        LocalDateTime ahora = Reloj.ahora();
        if (PlanTratamiento.ACEPTADO.equals(destino)) {
            plan.setFechaInicio(ahora);
        }
        if (PlanTratamiento.CANCELADO.equals(destino)) {

            plan.getPrestaciones().stream()
                    .filter(p -> Prestacion.PENDIENTE.equals(p.getEstado()))
                    .forEach(p -> p.setEstado(Prestacion.CANCELADA));
        }
        plan.setEstado(destino);
        plan.setUpdatedAt(ahora);
        return guardar(plan);
    }

    public PlanTratamiento marcarRealizada(String planId, int indice) {
        PlanTratamiento plan = obtener(planId);
        if (!PlanTratamiento.ACEPTADO.equals(plan.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden registrar procedimientos de un plan aceptado.");
        }
        if (indice < 0 || indice >= plan.getPrestaciones().size()) {
            throw new IllegalArgumentException("El procedimiento indicado no existe en el plan.");
        }
        Prestacion p = plan.getPrestaciones().get(indice);
        if (!Prestacion.PENDIENTE.equals(p.getEstado())) {
            throw new IllegalArgumentException("El procedimiento ya está " + p.getEstado().toLowerCase() + ".");
        }
        double factor = plan.getPresupuestoTotal() > 0 ? plan.getTotalFinal() / plan.getPresupuestoTotal() : 0;
        LocalDateTime ahora = Reloj.ahora();
        p.setEstado(Prestacion.REALIZADA);
        p.setValorCobrado(Math.round(p.getValor() * factor * 100.0) / 100.0);
        p.setFechaRealizacion(ahora);
        p.setRealizadaPor(usuarioActualEmail());

        boolean quedanPendientes = plan.getPrestaciones().stream().anyMatch(x -> Prestacion.PENDIENTE.equals(x.getEstado()));
        if (!quedanPendientes) {
            plan.setEstado(PlanTratamiento.FINALIZADO);
        }
        plan.setUpdatedAt(ahora);
        return guardar(plan);
    }

    private static String usuarioActualId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof UserPrincipal up ? up.getId() : null;
    }

    private static String usuarioActualEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getName() != null ? auth.getName() : "sistema";
    }
}
