package com.docquintero.consultorio.documentos.controller;

import com.docquintero.consultorio.documentos.model.Documento;
import com.docquintero.consultorio.documentos.model.TipoDocumento;
import com.docquintero.consultorio.historiaclinica.dto.AnulacionRequest;
import com.docquintero.consultorio.interfaces.IDocumentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/documentos")
@Tag(name = "Documentos", description = "Archivos adjuntos del paciente (radiografías, consentimientos, etc.), guardados cifrados")
public class DocumentoController {

    @Autowired
    private IDocumentoService service;

    @GetMapping("/paciente/{pid}")
    @Operation(summary = "Listar los documentos vigentes de un paciente")
    public ResponseEntity<List<Documento>> listarPorPaciente(@PathVariable String pid) {
        return ResponseEntity.ok(service.listarPorPaciente(pid));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un documento (PDF, JPG o PNG, máximo 10 MB)")
    public ResponseEntity<Documento> subir(
            @RequestParam String pacienteId,
            @RequestParam(required = false) String historiaClinicaId,
            @RequestParam TipoDocumento tipo,
            @RequestParam(required = false) String descripcion,
            @RequestPart MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.subir(pacienteId, historiaClinicaId, tipo, descripcion, file));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Descargar un documento")
    public ResponseEntity<byte[]> descargar(@PathVariable String id) {
        IDocumentoService.Archivo archivo = service.descargar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(archivo.nombre(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(archivo.contenido());
    }

    @PatchMapping("/{id}/anular")
    @Operation(summary = "Anular un documento indicando el motivo (no se borra)")
    public ResponseEntity<Documento> anular(@PathVariable String id, @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(service.anular(id, request.motivo()));
    }
}
