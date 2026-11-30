package com.docquintero.consultorio.documentos.model;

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

@Document(collection = "documents")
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
    @Field("patient_id")
    private String pacienteId;
    @Field("clinical_record_id")
    private String historiaClinicaId;
    @Field("file_name")
    private String nombre;
    @Field("type")
    private TipoDocumento tipo;
    @Field("description")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String descripcion;
    @Field("size_bytes")
    private Long tamanioBytes;
    @Field("mime_type")
    private String mimeType;

    @Field("gridfs_id")
    private String gridFsId;

    @Field("uploaded_by")

    private String subidoPor;
    @Field("uploaded_at")
    private LocalDateTime uploadedAt;

    @Field("status")

    private String estado;
    @Field("cancellation_reason")
    private String motivoAnulacion;
    @Field("cancelled_by")
    private String anuladoPor;
    @Field("cancelled_at")
    private LocalDateTime fechaAnulacion;
}
