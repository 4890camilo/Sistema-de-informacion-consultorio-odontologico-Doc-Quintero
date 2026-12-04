package com.docquintero.consultorio.reportes.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteSummary {
    private LocalDate desde;
    private LocalDate hasta;

    private long totalPacientes;

    private long totalCitas;

    private long citasCompletadas;

    private long citasCanceladas;
    private long citasNoAsistio;

    private long procedimientosRealizados;

    private double ingresosProcedimientos;

    private java.util.Map<String, Long> citasPorEstado;

    private java.util.List<CitaDelReporte> citas;

    private long minutosDisponibles;

    private long minutosOcupados;

    private double porcentajeOcupacion;

    public record CitaDelReporte(String id, java.time.LocalDateTime fechaHora, String paciente,
                                 String odontologoId, String estado, int duracionMinutos) {}
}
