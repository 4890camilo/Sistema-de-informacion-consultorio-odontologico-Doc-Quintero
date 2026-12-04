package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.historiaclinica.dto.HistoriaClinicaRequest;
import com.docquintero.consultorio.historiaclinica.dto.HistoriaClinicaResponse;
import com.docquintero.consultorio.historiaclinica.model.Anamnesis;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import com.docquintero.consultorio.interfaces.IHistoriaClinicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class HistoriaClinicaService implements IHistoriaClinicaService {

    @Autowired
    private HistoriaClinicaRepository repo;

    @Autowired
    private VinculacionHistoriaService vinculacion;

    @Autowired
    private com.docquintero.consultorio.pacientes.repo.PacienteRepository pacienteRepo;

    @Autowired
    private com.docquintero.consultorio.auth.repo.UsuarioRepository usuarioRepo;

    public HistoriaClinicaResponse obtenerPorPaciente(String pacienteId) {
        return repo.findByPacienteId(pacienteId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Historia clínica no encontrada"));
    }

    @Override
    public HistoriaClinicaResponse crear(HistoriaClinicaRequest request) {
        if (request.pacienteId() == null || !pacienteRepo.existsById(request.pacienteId())) {
            throw new IllegalArgumentException("El paciente indicado no existe.");
        }
        if (repo.findByPacienteId(request.pacienteId()).isPresent()) {
            throw new IllegalArgumentException("El paciente ya tiene una historia clínica");
        }

        Anamnesis anamnesis = request.anamnesis();
        validarCamposObligatorios(anamnesis);
        aplicarAuditoria(anamnesis);

        LocalDateTime ahora = Reloj.ahora();
        HistoriaClinica hc = HistoriaClinica.builder()
                .pacienteId(request.pacienteId())
                .responsableId(idUsuarioActual())
                .openedAt(ahora)
                .anamnesis(anamnesis)
                .createdAt(ahora)
                .updatedAt(ahora)
                .build();

        HistoriaClinica saved = repo.save(hc);
        vinculacion.vincular(saved);
        return mapToResponse(saved);
    }

    @Override
    public HistoriaClinicaResponse actualizar(String id, HistoriaClinicaRequest request) {
        HistoriaClinica hc = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Historia clínica no encontrada"));

        Anamnesis anamnesis = request.anamnesis();
        validarCamposObligatorios(anamnesis);
        aplicarAuditoria(anamnesis);

        hc.setAnamnesis(anamnesis);
        hc.setUpdatedAt(Reloj.ahora());

        HistoriaClinica saved = repo.save(hc);
        return mapToResponse(saved);
    }

    private void aplicarAuditoria(Anamnesis a) {
        if (a != null) {
            String currentUser = "sistema";
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                currentUser = auth.getName();
            }
            a.setUsuarioUltimaModificacion(currentUser);
            a.setFechaUltimaModificacion(Reloj.ahora());
        }
    }

    private static void validarCamposObligatorios(Anamnesis a) {
        if (a == null || a.getMotivoConsulta() == null || a.getMotivoConsulta().isBlank()) {
            throw new IllegalArgumentException("El motivo de consulta es obligatorio.");
        }
    }

    private String idUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return usuarioRepo.findByEmail(auth.getName()).map(u -> u.getId()).orElse(null);
    }

    private HistoriaClinicaResponse mapToResponse(HistoriaClinica hc) {
        String responsableNombre = hc.getResponsableId() == null ? null
                : usuarioRepo.findById(hc.getResponsableId()).map(u -> u.getNombre()).orElse(null);
        return new HistoriaClinicaResponse(
                hc.getId(), hc.getPacienteId(), hc.getAnamnesis(),
                hc.getCreatedAt(), hc.getUpdatedAt(),
                hc.getResponsableId(), responsableNombre,
                hc.getOpenedAt() != null ? hc.getOpenedAt() : hc.getCreatedAt(),
                hc.getEvolutionsCount(), hc.getLastEvolutionAt()
        );
    }
}
