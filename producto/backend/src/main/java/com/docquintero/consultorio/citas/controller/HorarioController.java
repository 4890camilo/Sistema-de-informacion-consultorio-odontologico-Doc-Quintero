package com.docquintero.consultorio.citas.controller;

import com.docquintero.consultorio.citas.model.HorarioAtencion;
import com.docquintero.consultorio.citas.service.HorarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@Tag(name = "Horarios de atención", description = "Franjas en que cada odontólogo atiende")
public class HorarioController {

    @Autowired
    private HorarioService service;

    @GetMapping("/{odontologoId}")
    @Operation(summary = "Horario de un odontólogo (o el horario por defecto si no tiene uno)")
    public ResponseEntity<HorarioAtencion> obtener(@PathVariable String odontologoId) {
        return ResponseEntity.ok(service.obtener(odontologoId));
    }

    @PutMapping("/{odontologoId}")
    @Operation(summary = "Guardar el horario de un odontólogo")
    public ResponseEntity<HorarioAtencion> guardar(@PathVariable String odontologoId,
                                                   @RequestBody List<HorarioAtencion.Franja> franjas) {
        return ResponseEntity.ok(service.guardar(odontologoId, franjas));
    }
}
