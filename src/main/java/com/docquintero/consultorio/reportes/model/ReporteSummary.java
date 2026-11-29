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
}
