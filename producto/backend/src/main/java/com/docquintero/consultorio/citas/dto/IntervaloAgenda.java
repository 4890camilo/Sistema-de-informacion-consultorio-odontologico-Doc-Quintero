package com.docquintero.consultorio.citas.dto;

import java.time.LocalDateTime;

public record IntervaloAgenda(LocalDateTime inicio, LocalDateTime fin, String estado) {
    public static final String LIBRE = "LIBRE";
    public static final String OCUPADO = "OCUPADO";
    public static final String PASADO = "PASADO";
}
