package com.docquintero.consultorio.auth.dto;

import com.docquintero.consultorio.auth.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioUpdateRequest(
        @NotBlank @Email String email,
        @NotBlank String nombre,
        @NotEmpty(message = "Debe asignar al menos un rol") Set<Rol> roles,
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password
) {}
