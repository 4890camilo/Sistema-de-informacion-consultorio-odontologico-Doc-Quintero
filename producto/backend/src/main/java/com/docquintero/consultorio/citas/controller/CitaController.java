package com.docquintero.consultorio.citas.controller;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.citas.dto.CitaEstadoRequest;
import com.docquintero.consultorio.citas.dto.CitaRequest;
import com.docquintero.consultorio.citas.dto.CitaResponse;
import com.docquintero.consultorio.interfaces.ICitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Gestión de agenda y estados de citas odontológicas")
public class CitaController {

    @Autowired
    private ICitaService service;

    @GetMapping
    @Operation(summary = "Listar todas las citas")
    public ResponseEntity<List<CitaResponse>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita por ID")
    public ResponseEntity<CitaResponse> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @GetMapping("/paciente/{pacienteId}")
    @Operation(summary = "Listar citas de un paciente")
    public ResponseEntity<List<CitaResponse>> listarPorPaciente(@PathVariable String pacienteId) {
        return ResponseEntity.ok(service.listarPorPaciente(pacienteId));
    }

    @GetMapping("/rango")
    @Operation(summary = "Filtrar citas por rango de fechas")
    public ResponseEntity<List<CitaResponse>> listarPorRango(
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        LocalDateTime desdeLdt = (desde != null && !desde.isBlank())
                ? (desde.contains("T") ? LocalDateTime.parse(desde) : LocalDateTime.parse(desde + "T00:00:00"))
                : Reloj.ahora().minusMonths(1);
        LocalDateTime hastaLdt = (hasta != null && !hasta.isBlank())
                ? (hasta.contains("T") ? LocalDateTime.parse(hasta) : LocalDateTime.parse(hasta + "T23:59:59"))
                : Reloj.ahora().plusMonths(1);
        return ResponseEntity.ok(service.listarPorRango(desdeLdt, hastaLdt));
    }

    @GetMapping("/disponibilidad")
    @Operation(summary = "Horas libres de un odontólogo en una fecha (HU-005)",
            description = "Según su horario de atención y sus citas no anuladas. fecha en formato yyyy-MM-dd.")
    public ResponseEntity<List<LocalDateTime>> disponibilidad(
            @RequestParam String odontologoId,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate fecha,
            @RequestParam(defaultValue = "30") int duracion) {
        return ResponseEntity.ok(service.disponibilidad(odontologoId, fecha, duracion));
    }

    @GetMapping("/agenda-dia")
    @Operation(summary = "Agenda del día de un odontólogo (HU-005)",
            description = "Intervalos del horario de atención marcados como LIBRE, OCUPADO o PASADO. fecha en formato yyyy-MM-dd.")
    public ResponseEntity<List<com.docquintero.consultorio.citas.dto.IntervaloAgenda>> agendaDelDia(
            @RequestParam String odontologoId,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate fecha) {
        return ResponseEntity.ok(service.agendaDelDia(odontologoId, fecha));
    }

    @PostMapping
    @Operation(summary = "Crear cita")
    public ResponseEntity<CitaResponse> crear(@Valid @RequestBody CitaRequest request) {
        return ResponseEntity.ok(service.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cita")
    public ResponseEntity<CitaResponse> actualizar(@PathVariable String id, @Valid @RequestBody CitaRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PutMapping("/{id}/reschedule")
    @Operation(summary = "Reprogramar fecha y hora de la cita")
    public ResponseEntity<CitaResponse> reprogramar(
            @PathVariable String id,
            @RequestParam String newDateTime) {
        LocalDateTime fechaHora = newDateTime.contains("T")
                ? LocalDateTime.parse(newDateTime.substring(0, 16))
                : LocalDateTime.parse(newDateTime + "T00:00:00");
        return ResponseEntity.ok(service.reprogramar(id, fechaHora));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de la cita")
    public ResponseEntity<CitaResponse> cambiarEstado(@PathVariable String id, @Valid @RequestBody CitaEstadoRequest request) {
        return ResponseEntity.ok(service.cambiarEstado(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar cita", description = "Anula la cita y conserva el registro con el motivo (opcional)")
    public ResponseEntity<Void> cancelar(@PathVariable String id, @RequestParam(required = false) String motivo) {
        service.cancelar(id, motivo);
        return ResponseEntity.noContent().build();
    }
}
