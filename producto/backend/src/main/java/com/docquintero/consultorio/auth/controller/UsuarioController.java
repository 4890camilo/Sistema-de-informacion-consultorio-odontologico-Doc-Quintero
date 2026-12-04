package com.docquintero.consultorio.auth.controller;

import com.docquintero.consultorio.auth.dto.UsuarioResponse;
import com.docquintero.consultorio.auth.dto.UsuarioUpdateRequest;
import com.docquintero.consultorio.auth.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Consulta, edición y desactivación de cuentas (solo administradores)")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @GetMapping
    @Operation(summary = "Listar cuentas")
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una cuenta")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable String id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar nombre, correo, roles y, opcionalmente, la contraseña")
    public ResponseEntity<UsuarioResponse> actualizar(@PathVariable String id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar una cuenta: no puede iniciar sesión y su token deja de servir")
    public ResponseEntity<UsuarioResponse> desactivar(@PathVariable String id) {
        return ResponseEntity.ok(service.cambiarEstado(id, false));
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Reactivar una cuenta")
    public ResponseEntity<UsuarioResponse> activar(@PathVariable String id) {
        return ResponseEntity.ok(service.cambiarEstado(id, true));
    }
}
