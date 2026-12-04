package com.docquintero.consultorio.citas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HorarioAtencion {

    private String odontologoId;
    private List<Franja> franjas;
    private String actualizadoPor;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Franja {
        private DayOfWeek dia;
        private LocalTime inicio;
        private LocalTime fin;

        @Builder.Default
        private int intervaloMinutos = 30;

        public Franja(DayOfWeek dia, LocalTime inicio, LocalTime fin) {
            this(dia, inicio, fin, 30);
        }
    }
}
