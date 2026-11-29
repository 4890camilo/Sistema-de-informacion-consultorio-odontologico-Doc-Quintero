package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "planes_tratamiento")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanTratamiento {
    public static final String BORRADOR = "BORRADOR";
    public static final String ACEPTADO = "ACEPTADO";
    public static final String FINALIZADO = "FINALIZADO";
    public static final String CANCELADO = "CANCELADO";

    @Id
    private String id;
    @Indexed
    private String pacienteId;
    private String profesionalId;
    private String profesionalEmail;
    private String nombre;
    private List<Prestacion> prestaciones;

    private Double presupuestoTotal;
    private Double descuento;
    private Double totalFinal;

    private LocalDateTime fechaInicio;
    private LocalDateTime fechaCierreEstimado;

    private String estado;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
