package com.docquintero.consultorio.historiaclinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EvolucionRequest(

        LocalDateTime fecha,

        @NotBlank(message = "El diagnóstico es obligatorio")
        @Size(max = 2000)
        String diagnostico,

        @NotBlank(message = "El tratamiento realizado es obligatorio")
        @Size(max = 2000)
        String tratamiento,

        @Size(max = 4000)
        String descripcion,

        @Size(max = 200)
        String piezasDentales,

        @Size(max = 1000)
        String materialesUsados,

        @Size(max = 2000)
        String observaciones
) {}
