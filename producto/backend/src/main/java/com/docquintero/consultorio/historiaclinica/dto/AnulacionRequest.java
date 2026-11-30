package com.docquintero.consultorio.historiaclinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnulacionRequest(
        @NotBlank(message = "Debe indicar el motivo de la anulación")
        @Size(max = 500)
        String motivo
) {}
