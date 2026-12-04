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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Random;

@Document(collection = "clinical_evolutions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Evolucion {

    public static final String ACTIVA = "ACTIVA";
    public static final String ANULADA = "ANULADA";

    private static final Pattern PIEZA_FDI = Pattern.compile("\\b([1-8][1-8])\\b");

    @Id
    private String id;

    @Indexed
    @Field("clinical_record_id")
    private String historiaClinicaId;

    @Field("patient_id")
    private String pacienteId;

    @Field("appointment_id")
    private String citaId;

    @Field("dentist_id")
    private String profesionalId;

    @Field("dentist_email")
    private String profesionalEmail;

    @Field("performed_at")
    private LocalDateTime fecha;

    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private List<Diagnosis> diagnoses;

    @Field("treatment")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String tratamiento;

    @Field("observations")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String observaciones;

    @Field("description")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String descripcion;

    @Field("session_odontogram")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private SessionOdontogram sessionOdontogram;

    @Field("materials_used")
    private String materialesUsados;

    @Field("status")
    private String estado;

    @Field("cancellation_reason")
    private String motivoAnulacion;

    @Field("cancelled_by")
    private String anuladaPor;

    @Field("cancelled_at")
    private LocalDateTime fechaAnulacion;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Diagnosis {
        @Field("cie10_code")
        private String cie10Code;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SessionOdontogram {
        @Field("teeth_changes")
        private List<HistoriaClinica.Tooth> teethChanges;
    }

    public String getDiagnostico() {
        return diagnoses == null || diagnoses.isEmpty() ? null : diagnoses.get(0).getDescription();
    }

    public void setDiagnostico(String descripcion) {
        String codigo = getCodigoCie10();
        this.diagnoses = descripcion == null ? new ArrayList<>() : new ArrayList<>(List.of(new Diagnosis(codigo, descripcion)));
    }

    public String getCodigoCie10() {
        return diagnoses == null || diagnoses.isEmpty() ? null : diagnoses.get(0).getCie10Code();
    }

    public void setCodigoCie10(String codigo) {
        if (diagnoses == null || diagnoses.isEmpty()) {
            diagnoses = new ArrayList<>(List.of(new Diagnosis(codigo, null)));
        } else {
            diagnoses.get(0).setCie10Code(codigo);
        }
    }

    public String getPiezasDentales() {
        if (sessionOdontogram == null || sessionOdontogram.getTeethChanges() == null
                || sessionOdontogram.getTeethChanges().isEmpty()) {
            return null;
        }
        return sessionOdontogram.getTeethChanges().stream()
                .map(t -> String.valueOf(t.getFdiCode())).collect(Collectors.joining(", "));
    }

    public void setPiezasDentales(String piezas) {
        this.sessionOdontogram = sesionDesdeTexto(piezas);
    }

    static SessionOdontogram sesionDesdeTexto(String piezas) {
        if (piezas == null || piezas.isBlank()) {
            return null;
        }
        List<HistoriaClinica.Tooth> dientes = new ArrayList<>();
        Matcher m = PIEZA_FDI.matcher(piezas);
        while (m.find()) {
            int fdi = Integer.parseInt(m.group(1));
            if (dientes.stream().noneMatch(t -> t.getFdiCode() == fdi)) {
                dientes.add(HistoriaClinica.Tooth.builder().fdiCode(fdi).status("TRATADA").build());
            }
        }
        return dientes.isEmpty() ? null : new SessionOdontogram(dientes);
    }

    public static class EvolucionBuilder {
        public EvolucionBuilder diagnostico(String descripcion) {
            String codigo = diagnoses != null && !diagnoses.isEmpty() ? diagnoses.get(0).getCie10Code() : null;
            return diagnoses(descripcion == null ? new ArrayList<>()
                    : new ArrayList<>(List.of(new Diagnosis(codigo, descripcion))));
        }

        public EvolucionBuilder codigoCie10(String codigo) {
            String descripcion = diagnoses != null && !diagnoses.isEmpty() ? diagnoses.get(0).getDescription() : null;
            return diagnoses(new ArrayList<>(List.of(new Diagnosis(codigo, descripcion))));
        }

        public EvolucionBuilder piezasDentales(String piezas) {
            return sessionOdontogram(sesionDesdeTexto(piezas));
        }
    }
}
