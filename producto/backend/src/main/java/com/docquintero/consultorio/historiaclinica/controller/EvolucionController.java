package com.docquintero.consultorio.historiaclinica.controller;

import com.docquintero.consultorio.historiaclinica.dto.AnulacionRequest;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionRequest;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionResponse;
import com.docquintero.consultorio.interfaces.IEvolucionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historia-clinica/{hcId}/evoluciones")
@Tag(name = "Evoluciones", description = "Registro cronológico de evoluciones clínicas (RF-012)")
public class EvolucionController {

    @Autowired
    private IEvolucionService service;

    @GetMapping
    @Operation(summary = "Listar evoluciones de la historia clínica (más reciente primero)")
    public ResponseEntity<List<EvolucionResponse>> listar(@PathVariable String hcId) {
        return ResponseEntity.ok(service.listar(hcId));
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva evolución")
    public ResponseEntity<EvolucionResponse> crear(@PathVariable String hcId, @Valid @RequestBody EvolucionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(hcId, request));
    }

    @PatchMapping("/{id}/anular")
    @Operation(summary = "Anular una evolución indicando el motivo (no se borra)")
    public ResponseEntity<EvolucionResponse> anular(@PathVariable String hcId, @PathVariable String id,
                                                    @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(service.anular(hcId, id, request.motivo()));
    }
}
