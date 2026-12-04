package com.docquintero.consultorio.historiaclinica.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record PlanTratamientoRequest(
        @NotBlank String pacienteId,
        @NotBlank @Size(max = 200) String nombre,
        @NotEmpty(message = "El plan debe tener al menos un procedimiento") List<@Valid PrestacionRequest> prestaciones,
        @PositiveOrZero Double descuento
) {
    public record PrestacionRequest(
            @Size(max = 20) String codigo,
            @NotBlank(message = "Cada procedimiento debe tener nombre") @Size(max = 200) String nombre,
            @Size(max = 50) String piezaDental,
            @NotNull @PositiveOrZero Double valor,
            @Size(max = 500) String observaciones
    ) {}
}
