package com.docquintero.consultorio.historiaclinica.model;

import com.docquintero.consultorio.security.EncryptedField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "evoluciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Evolucion {

    public static final String ACTIVA = "ACTIVA";
    public static final String ANULADA = "ANULADA";

    @Id
    private String id;

    @Indexed
    private String historiaClinicaId;
    private String pacienteId;

    private String profesionalId;
    private String profesionalEmail;

    private LocalDateTime fecha;

    @EncryptedField
    private String diagnostico;

    @EncryptedField
    private String tratamiento;

    @EncryptedField
    private String descripcion;

    private String piezasDentales;
    private String materialesUsados;

    @EncryptedField
    private String observaciones;

    private String estado;
    private String motivoAnulacion;
    private String anuladaPor;
    private LocalDateTime fechaAnulacion;

    private LocalDateTime createdAt;
}
