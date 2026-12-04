package com.docquintero.consultorio.historiaclinica.dto;

import jakarta.validation.constraints.NotBlank;

import com.docquintero.consultorio.historiaclinica.model.Anamnesis;

public record HistoriaClinicaRequest(
    @jakarta.validation.constraints.NotBlank(message = "Debe indicar el paciente") String pacienteId,
    @jakarta.validation.constraints.NotNull(message = "Debe incluir la anamnesis") Anamnesis anamnesis
) {}
