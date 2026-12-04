package com.docquintero.consultorio.pacientes.model;

import com.docquintero.consultorio.config.CsfleConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;
import org.springframework.data.mongodb.core.mapping.Field;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Deterministic;
import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Random;

@Document(collection = "patients")
@TypeAlias("com.docquintero.consultorio.model.Patient")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Paciente {

    @Id
    private String id;

    @Field("document_type")
    private String tipoDocumento;

    @Field("document_number")
    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Deterministic, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String identificationNumber;

    @Field("first_name")
    private String firstName;

    @Field("last_name")
    private String lastName;

    @Field("full_name_search")
    private String fullNameSearch;

    @Field("preferred_name")
    private String nombreSocial;

    @Field("birth_date")
    private LocalDate birthDate;

    private Demographics demographics;

    private Contact contact;

    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private Medical medical;

    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private Guardian guardian;

    @Field("contact_history")
    @Builder.Default
    private List<ContactLog> contactHistory = new ArrayList<>();

    @Field("patient_type")
    private String tipoPaciente;

    @Field("referral_source")
    private String comoNosConocio;

    @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
    private String notes;

    @Field("is_active")
    @Builder.Default
    private boolean active = true;

    @Field("created_by")
    private String createdBy;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Demographics {
        private String sex;
        private String gender;
        @Field("marital_status")
        private String maritalStatus;
        private String occupation;
        private String employer;
        private String city;
        private String department;
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
        private String address;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Contact {
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
        private String phone;
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
        private String landline;
        private String email;
        @Field("preferred_channel")
        private String preferredChannel;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Medical {
        @Field("blood_type")
        private String bloodType;
        @Builder.Default
        private List<String> allergies = new ArrayList<>();
        @Builder.Default
        private List<String> medications = new ArrayList<>();
        @Builder.Default
        private List<String> conditions = new ArrayList<>();
        private String insurer;
        @Field("insurer_number")
        private String insurerNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Acudiente {
        @Field("full_name")
        private String nombre;
        @Field("document_number")
        private String identificacion;
        @Field("relationship")
        private String parentesco;
        @Field("phone")
        private String telefono;
    }

    public static class Guardian extends Acudiente {
        public Guardian() {
        }

        public Guardian(Acudiente a) {
            super(a.getNombre(), a.getIdentificacion(), a.getParentesco(), a.getTelefono());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ContactLog {
        @Field("contacted_at")
        private LocalDateTime contactedAt;
        private String channel;
        private String purpose;
        private String outcome;
        @Field("user_id")
        private String userId;
    }

    private Demographics dem() {
        if (demographics == null) demographics = new Demographics();
        return demographics;
    }

    private Contact con() {
        if (contact == null) contact = new Contact();
        return contact;
    }

    private Medical med() {
        if (medical == null) medical = new Medical();
        return medical;
    }

    public String getSexo() { return demographics == null ? null : demographics.getSex(); }
    public void setSexo(String v) { dem().setSex(v); }
    public String getGenero() { return demographics == null ? null : demographics.getGender(); }
    public void setGenero(String v) { dem().setGender(v); }
    public String getOcupacion() { return demographics == null ? null : demographics.getOccupation(); }
    public void setOcupacion(String v) { dem().setOccupation(v); }
    public String getEmpleador() { return demographics == null ? null : demographics.getEmployer(); }
    public void setEmpleador(String v) { dem().setEmployer(v); }
    public String getCiudad() { return demographics == null ? null : demographics.getCity(); }
    public void setCiudad(String v) { dem().setCity(v); }
    public String getDepartamento() { return demographics == null ? null : demographics.getDepartment(); }
    public void setDepartamento(String v) { dem().setDepartment(v); }
    public String getAddress() { return demographics == null ? null : demographics.getAddress(); }
    public void setAddress(String v) { dem().setAddress(v); }

    public String getPhone() { return contact == null ? null : contact.getPhone(); }
    public void setPhone(String v) { con().setPhone(v); }
    public String getTelefonoFijo() { return contact == null ? null : contact.getLandline(); }
    public void setTelefonoFijo(String v) { con().setLandline(v); }
    public String getEmail() { return contact == null ? null : contact.getEmail(); }
    public void setEmail(String v) { con().setEmail(v); }

    public String getBloodType() { return medical == null ? null : medical.getBloodType(); }
    public void setBloodType(String v) { med().setBloodType(v); }
    public String getAllergies() { return medical == null ? null : unir(medical.getAllergies()); }
    public void setAllergies(String v) { med().setAllergies(separar(v)); }
    public String getCurrentMedications() { return medical == null ? null : unir(medical.getMedications()); }
    public void setCurrentMedications(String v) { med().setMedications(separar(v)); }
    public String getChronicDiseases() { return medical == null ? null : unir(medical.getConditions()); }
    public void setChronicDiseases(String v) { med().setConditions(separar(v)); }
    public String getInsurance() { return medical == null ? null : medical.getInsurer(); }
    public void setInsurance(String v) { med().setInsurer(v); }
    public String getInsuranceNumber() { return medical == null ? null : medical.getInsurerNumber(); }
    public void setInsuranceNumber(String v) { med().setInsurerNumber(v); }

    public String getObservaciones() { return notes; }
    public void setObservaciones(String v) { this.notes = v; }

    public Acudiente getAcudiente() { return guardian; }
    public void setAcudiente(Acudiente a) { this.guardian = a == null ? null : (a instanceof Guardian g ? g : new Guardian(a)); }

    public void actualizarBusqueda() {
        this.fullNameSearch = normalizar((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName));
    }

    public static String normalizar(String texto) {
        if (texto == null) return null;
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    static List<String> separar(String texto) {
        if (texto == null || texto.isBlank()) return new ArrayList<>();
        return new ArrayList<>(Arrays.stream(texto.split("[,;\\n]")).map(String::trim).filter(s -> !s.isEmpty()).toList());
    }

    static String unir(List<String> lista) {
        return lista == null || lista.isEmpty() ? null : String.join(", ", lista);
    }

    public static class PacienteBuilder {
        public PacienteBuilder phone(String phone) {
            if (contact == null) contact = new Contact();
            contact.setPhone(phone);
            return this;
        }

        public PacienteBuilder email(String email) {
            if (contact == null) contact = new Contact();
            contact.setEmail(email);
            return this;
        }
    }
}
