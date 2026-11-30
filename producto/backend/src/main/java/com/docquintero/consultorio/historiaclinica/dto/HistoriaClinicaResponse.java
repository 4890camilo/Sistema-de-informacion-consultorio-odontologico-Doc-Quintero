package com.docquintero.consultorio.historiaclinica.dto;

import com.docquintero.consultorio.historiaclinica.model.Anamnesis;

import java.time.LocalDateTime;

public record HistoriaClinicaResponse(
    String id,
    String pacienteId,
    Anamnesis anamnesis,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String responsableId,
    String responsableNombre,
    LocalDateTime openedAt,
    int evolutionsCount,
    LocalDateTime lastEvolutionAt
) {}
