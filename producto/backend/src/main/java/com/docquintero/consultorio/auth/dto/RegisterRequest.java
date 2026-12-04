package com.docquintero.consultorio.auth.dto;

import com.docquintero.consultorio.auth.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RegisterRequest(
    @NotBlank @Email String email,
    @NotBlank @Size(min = 6) String password,
    @NotBlank String nombre,
    @NotEmpty(message = "Debe asignar un rol: Administrador, Odontólogo o Auxiliar") Set<Rol> roles
) {}
