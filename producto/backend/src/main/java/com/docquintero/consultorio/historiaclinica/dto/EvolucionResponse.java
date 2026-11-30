package com.docquintero.consultorio.historiaclinica.dto;

import java.time.LocalDateTime;

public record EvolucionResponse(
        String id,
        String historiaClinicaId,
        String pacienteId,
        String profesionalId,
        String profesionalEmail,
        LocalDateTime fecha,
        String diagnostico,
        String tratamiento,
        String descripcion,
        String piezasDentales,
        String materialesUsados,
        String observaciones,
        String estado,
        String motivoAnulacion,
        String anuladaPor,
        LocalDateTime fechaAnulacion,
        LocalDateTime createdAt,
        String codigoCie10,
        String citaId
) {}
