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
        @jakarta.validation.constraints.Pattern(regexp = "^[0-9,;\s-]*$", message = "Indique las piezas con su número FDI, separadas por comas")
        String piezasDentales,

        @Size(max = 1000)
        String materialesUsados,

        @NotBlank(message = "Las observaciones son obligatorias")
        @Size(max = 2000)
        String observaciones,

        @Size(max = 10)
        String codigoCie10,

        String citaId
) {

    public EvolucionRequest(LocalDateTime fecha, String diagnostico, String tratamiento, String descripcion,
                            String piezasDentales, String materialesUsados, String observaciones) {
        this(fecha, diagnostico, tratamiento, descripcion, piezasDentales, materialesUsados, observaciones, null, null);
    }
}
