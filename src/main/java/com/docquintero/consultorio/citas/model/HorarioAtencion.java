package com.docquintero.consultorio.citas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Document(collection = "horarios_atencion")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HorarioAtencion {

    @Id
    private String id;

    @Indexed(unique = true)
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
    }
}
