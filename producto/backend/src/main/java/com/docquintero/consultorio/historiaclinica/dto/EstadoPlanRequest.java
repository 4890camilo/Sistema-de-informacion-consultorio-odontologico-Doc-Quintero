package com.docquintero.consultorio.historiaclinica.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoPlanRequest(@NotBlank String estado) {}
