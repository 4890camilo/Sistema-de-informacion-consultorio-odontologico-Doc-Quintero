package com.docquintero.consultorio.auth.controller;

import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/odontologos")
@Tag(name = "Odontólogos", description = "Profesionales activos con rol odontólogo")
public class OdontologoController {

    public record OdontologoResponse(String id, String nombre) {}

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    @Operation(summary = "Listar odontólogos activos")
    public ResponseEntity<List<OdontologoResponse>> listar() {
        return ResponseEntity.ok(usuarioRepository.findByRolesContainingAndActiveTrue(Rol.ODONTOLOGO).stream()
                .map(u -> new OdontologoResponse(u.getId(), u.getNombre()))
                .sorted(Comparator.comparing(OdontologoResponse::nombre, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList());
    }
}
