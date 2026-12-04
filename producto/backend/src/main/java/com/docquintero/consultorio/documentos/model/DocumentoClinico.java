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
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "clinical_documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoClinico {
    @Id
    private String id;
    @Field("patient_id")
    private String pacienteId;
    @Field("dentist_id")
    private String profesionalId;
    @Field("type")
    private String tipo;
    @Field("title")
    private String titulo;
    @Field("content_html")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String contenidoHtml;
    @Field("status")
    private String estado;
    @Field("created_at")
    private LocalDateTime createdAt;
}
