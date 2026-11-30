package com.docquintero.consultorio.historiaclinica.controller;

import com.docquintero.consultorio.historiaclinica.dto.EstadoPlanRequest;
import com.docquintero.consultorio.historiaclinica.dto.PlanTratamientoRequest;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.service.PlanTratamientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes-tratamiento")
@Tag(name = "Planes de tratamiento", description = "Planes y presupuestos guardados en MongoDB")
public class PlanTratamientoController {

    @Autowired
    private PlanTratamientoService service;

    @PostMapping
    @Operation(summary = "Crear un plan (los totales los calcula el servidor)")
    public ResponseEntity<PlanTratamiento> crear(@Valid @RequestBody PlanTratamientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @GetMapping("/paciente/{pacienteId}")
    @Operation(summary = "Planes de un paciente, del más reciente al más antiguo")
    public ResponseEntity<List<PlanTratamiento>> listarPorPaciente(@PathVariable String pacienteId) {
        return ResponseEntity.ok(service.listarPorPaciente(pacienteId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un plan")
    public ResponseEntity<PlanTratamiento> obtener(@PathVariable String id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado: ACEPTADO, FINALIZADO o CANCELADO")
    public ResponseEntity<PlanTratamiento> cambiarEstado(@PathVariable String id, @Valid @RequestBody EstadoPlanRequest request) {
        return ResponseEntity.ok(service.cambiarEstado(id, request.estado()));
    }

    @PatchMapping("/{id}/prestaciones/{indice}/realizar")
    @Operation(summary = "Registrar un procedimiento del plan como realizado")
    public ResponseEntity<PlanTratamiento> marcarRealizada(@PathVariable String id, @PathVariable int indice) {
        return ResponseEntity.ok(service.marcarRealizada(id, indice));
    }
}
