package com.docquintero.consultorio.citas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    @Id
    private String id;

    @Indexed
    @Field("patient_id")
    private String pacienteId;

    @Field("patient_name")
    private String patientName;

    @Field("dentist_id")
    private String odontologoId;

    @Indexed
    @Field("start_at")
    private LocalDateTime fechaHora;

    @Field("end_at")
    private LocalDateTime endAt;

    @Field("duration_minutes")
    private Integer duracionMinutos;

    @Field("slot_minutes")
    private Integer duracionBloque;

    @Field("status")
    private EstadoCita estado;

    @Field("occupies_slot")
    private boolean occupiesSlot;

    @Field("reason")
    private TipoCita tipo;

    @Field("notes")
    private String notas;

    @Field("internal_notes")
    private String comentarioInterno;

    @Field("notify_patient")
    private boolean notificarPaciente;

    private Cancellation cancellation;

    @Field("rescheduled_from")
    private LocalDateTime rescheduledFrom;

    @Field("status_history")
    private List<EstadoHistorial> historialEstados;

    @Field("created_by")
    private String createdBy;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EstadoHistorial {
        private EstadoCita estado;
        private String usuarioId;
        private LocalDateTime fechaHora;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Cancellation {
        private String reason;
        @Field("cancelled_at")
        private LocalDateTime cancelledAt;
        @Field("cancelled_by")
        private String cancelledBy;
    }

    public int duracionEfectiva() {
        if (duracionBloque != null && duracionBloque > 0) return duracionBloque;
        if (duracionMinutos != null && duracionMinutos > 0) return duracionMinutos;
        return 30;
    }

    public void completarCamposDerivados() {
        this.endAt = fechaHora == null ? null : fechaHora.plusMinutes(duracionEfectiva());
        this.occupiesSlot = estado != EstadoCita.ANULADA;
    }
}
