package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prestacion {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String REALIZADA = "REALIZADA";
    public static final String CANCELADA = "CANCELADA";

    private String codigo;
    private String nombre;
    private String piezaDental;

    private Double valor;

    private Double valorCobrado;
    private String estado;
    private String observaciones;
    private LocalDateTime fechaRealizacion;
    private String realizadaPor;
}
