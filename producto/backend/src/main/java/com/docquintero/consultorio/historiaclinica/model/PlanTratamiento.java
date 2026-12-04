package com.docquintero.consultorio.historiaclinica.model;

import com.docquintero.consultorio.config.CsfleConfig;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;
import org.springframework.data.mongodb.core.mapping.Field;
import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Random;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "treatment_plans")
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
    @Field("patient_id")
    private String pacienteId;
    @Field("dentist_id")
    private String profesionalId;
    @Field("dentist_email")
    private String profesionalEmail;
    @Field("name")
    private String nombre;
    @Field("items")
    private List<Prestacion> prestaciones;

    @Field("subtotal")

    private Double presupuestoTotal;
    @Field("discount")
    private Double descuento;
    @Field("total")
    private Double totalFinal;

    @Field("started_at")

    private LocalDateTime fechaInicio;
    @Field("estimated_end_at")
    private LocalDateTime fechaCierreEstimado;

    @Field("status")

    private String estado;
    @Field("created_at")
    private LocalDateTime createdAt;
    @Field("updated_at")
    private LocalDateTime updatedAt;
}
