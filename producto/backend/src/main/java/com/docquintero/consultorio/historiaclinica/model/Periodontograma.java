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
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "periodontograms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Periodontograma {
    @Id
    private String id;
    @Field("clinical_record_id")
    private String historiaClinicaId;
    @Field("patient_id")
    private String pacienteId;
    private Integer version;
    @Field("recorded_at")
    private LocalDateTime fechaRegistro;
    @Field("records")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private List<RegistroPeriodontal> registros;
    @Field("dentist_id")
    private String odontologoId;
    @Field("is_active")
    private boolean activo = true;
}
