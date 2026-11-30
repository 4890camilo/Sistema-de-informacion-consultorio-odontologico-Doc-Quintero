package com.docquintero.consultorio.documentos.controller;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.documentos.model.DocumentoClinico;
import com.docquintero.consultorio.documentos.repo.DocumentoClinicoRepository;
import com.docquintero.consultorio.documentos.service.TemplateService;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/documentos-clinicos")
public class DocumentoClinicoController {

    @Autowired
    private TemplateService templateService;

    @Autowired
    private DocumentoClinicoRepository repo;

    @Autowired
    private PacienteRepository pacienteRepo;

    @PostMapping("/generar-receta")
    public ResponseEntity<DocumentoClinico> generarReceta(@Valid @RequestBody RecetaRequest request) {
        if (!pacienteRepo.existsById(request.pacienteId())) {
            throw new IllegalArgumentException("El paciente indicado no existe.");
        }
        String html = templateService.generarReceta(request.pacienteNombre(), request.profesionalNombre(),
                request.medicamentos(), request.indicaciones());
        DocumentoClinico doc = DocumentoClinico.builder()
                .pacienteId(request.pacienteId())
                .profesionalId(usuarioActualId())
                .tipo("RECETA")
                .titulo("Receta Médica - " + request.pacienteNombre())
                .contenidoHtml(html)
                .estado("ACTIVO")
                .createdAt(Reloj.ahora())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(doc));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<DocumentoClinico>> listarPorPaciente(@PathVariable String pacienteId) {
        return ResponseEntity.ok(repo.findByPacienteIdOrderByCreatedAtDesc(pacienteId));
    }

    private static String usuarioActualId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof UserPrincipal up ? up.getId() : null;
    }

    public record RecetaRequest(@NotBlank String pacienteId, @NotBlank String pacienteNombre,
                                @NotBlank String profesionalNombre, @NotBlank String medicamentos,
                                String indicaciones) {}
}
