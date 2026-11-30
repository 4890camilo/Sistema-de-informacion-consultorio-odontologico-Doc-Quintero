package com.docquintero.consultorio.historiaclinica.model;

import com.docquintero.consultorio.config.CsfleConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Random;

@Document(collection = "clinical_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaClinica {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field("patient_id")
    private String pacienteId;

    @Field("responsible_dentist_id")
    private String responsableId;

    @Field("opened_at")
    private LocalDateTime openedAt;

    @Field("chief_complaint")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String chiefComplaint;

    @Field("background")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private Anamnesis anamnesis;

    @Field("current_odontogram")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private OdontogramaActual currentOdontogram;

    @Field("treatment_plan")
    @Builder.Default
    private List<PlanItem> treatmentPlan = new ArrayList<>();

    @Field("evolutions_count")
    private int evolutionsCount;

    @Field("last_evolution_at")
    private LocalDateTime lastEvolutionAt;

    @Field("diagnoses_cie10")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private List<String> diagnosticosCie10;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OdontogramaActual {
        @Field("updated_at")
        private LocalDateTime updatedAt;

        private String dentition;
        private List<Tooth> teeth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Tooth {
        @Field("fdi_code")
        private Integer fdiCode;
        private String status;
        private List<Surface> surfaces;
        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Surface {
        private String surface;
        private String condition;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanItem {
        private String procedure;
        @Field("tooth_fdi")
        private Integer toothFdi;
        private String status;
        private Integer priority;
    }

    public void antesDeGuardar() {
        if (anamnesis != null && anamnesis.getMotivoConsulta() != null) {
            chiefComplaint = anamnesis.getMotivoConsulta();
        }
    }

    public void despuesDeLeer() {
        if (anamnesis != null && chiefComplaint != null) {
            anamnesis.setMotivoConsulta(chiefComplaint);
        }
    }
}
