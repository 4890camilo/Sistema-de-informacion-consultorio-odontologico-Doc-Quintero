package com.docquintero.consultorio.documentos.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "documentos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Documento {

    public static final String ACTIVO = "ACTIVO";
    public static final String ANULADO = "ANULADO";

    @Id
    private String id;
    @Indexed
    private String pacienteId;
    private String historiaClinicaId;
    private String nombre;
    private TipoDocumento tipo;
    private String descripcion;
    private Long tamanioBytes;
    private String mimeType;

    private String gridFsId;

    private String subidoPor;
    private LocalDateTime uploadedAt;

    private String estado;
    private String motivoAnulacion;
    private String anuladoPor;
    private LocalDateTime fechaAnulacion;
}
