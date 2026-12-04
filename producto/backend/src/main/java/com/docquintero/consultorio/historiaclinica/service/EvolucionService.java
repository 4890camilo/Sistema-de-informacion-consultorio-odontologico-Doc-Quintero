package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionRequest;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionResponse;
import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.repo.EvolucionRepository;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import com.docquintero.consultorio.interfaces.IEvolucionService;
import com.docquintero.consultorio.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EvolucionService implements IEvolucionService {

    @Autowired
    private EvolucionRepository repo;

    @Autowired
    private HistoriaClinicaRepository historiaRepo;

    @Override
    public List<EvolucionResponse> listar(String hcId) {
        buscarHistoria(hcId);
        return repo.findByHistoriaClinicaIdOrderByFechaAscCreatedAtAsc(hcId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public EvolucionResponse crear(String hcId, EvolucionRequest request) {
        HistoriaClinica hc = buscarHistoria(hcId);
        LocalDateTime ahora = Reloj.ahora();
        LocalDateTime fecha = request.fecha() != null ? request.fecha() : ahora;
        if (fecha.isAfter(ahora.plusMinutes(1))) {
            throw new IllegalArgumentException("La fecha de la evolución no puede estar en el futuro.");
        }

        Evolucion evolucion = Evolucion.builder()
                .historiaClinicaId(hc.getId())
                .pacienteId(hc.getPacienteId())
                .profesionalId(usuarioActualId())
                .profesionalEmail(usuarioActualEmail())
                .fecha(fecha)
                .citaId(request.citaId())
                .diagnostico(request.diagnostico().trim())
                .codigoCie10(request.codigoCie10() == null || request.codigoCie10().isBlank() ? null : request.codigoCie10().trim().toUpperCase())
                .tratamiento(request.tratamiento().trim())
                .descripcion(request.descripcion())
                .piezasDentales(request.piezasDentales())
                .materialesUsados(request.materialesUsados())
                .observaciones(request.observaciones().trim())
                .estado(Evolucion.ACTIVA)
                .createdAt(ahora)
                .build();
        Evolucion guardada = repo.save(evolucion);

        hc.setEvolutionsCount(hc.getEvolutionsCount() + 1);
        if (hc.getLastEvolutionAt() == null || fecha.isAfter(hc.getLastEvolutionAt())) {
            hc.setLastEvolutionAt(fecha);
        }
        hc.setUpdatedAt(ahora);
        historiaRepo.save(hc);
        return mapToResponse(guardada);
    }

    @Override
    public EvolucionResponse anular(String hcId, String evolucionId, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el motivo de la anulación.");
        }
        Evolucion evolucion = repo.findById(evolucionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evolución no encontrada"));
        if (!evolucion.getHistoriaClinicaId().equals(hcId)) {
            throw new IllegalArgumentException("La evolución no pertenece a la historia clínica indicada.");
        }
        if (Evolucion.ANULADA.equals(evolucion.getEstado())) {
            throw new IllegalArgumentException("La evolución ya está anulada.");
        }
        evolucion.setEstado(Evolucion.ANULADA);
        evolucion.setMotivoAnulacion(motivo.trim());
        evolucion.setAnuladaPor(usuarioActualEmail());
        evolucion.setFechaAnulacion(Reloj.ahora());
        return mapToResponse(repo.save(evolucion));
    }

    private HistoriaClinica buscarHistoria(String hcId) {

        return historiaRepo.findById(hcId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El paciente no tiene historia clínica. Debe crearse primero la historia clínica del paciente."));
    }

    private static String usuarioActualId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal up) {
            return up.getId();
        }
        return null;
    }

    private static String usuarioActualEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() ? auth.getName() : "sistema";
    }

    private EvolucionResponse mapToResponse(Evolucion e) {
        return new EvolucionResponse(
                e.getId(), e.getHistoriaClinicaId(), e.getPacienteId(),
                e.getProfesionalId(), e.getProfesionalEmail(), e.getFecha(),
                e.getDiagnostico(), e.getTratamiento(), e.getDescripcion(),
                e.getPiezasDentales(), e.getMaterialesUsados(), e.getObservaciones(),
                e.getEstado(), e.getMotivoAnulacion(), e.getAnuladaPor(), e.getFechaAnulacion(),
                e.getCreatedAt(), e.getCodigoCie10(), e.getCitaId()
        );
    }
}
