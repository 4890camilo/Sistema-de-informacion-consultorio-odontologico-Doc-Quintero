package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Anamnesis {

    @Transient
    private String motivoConsulta;

    @Field("under_medical_treatment")
    private boolean enTratamientoMedico;
    @Field("treatment_detail")
    private String detalleTratamiento;

    private String medicamentos;
    private String alergias;

    @Field("personal")
    private List<String> enfermedadesSistemicas;

    @Field("family")
    private List<String> antecedentesFamiliares;

    @Field("surgical")
    private String antecedentesQuirurgicos;

    @Field("habits")
    private List<String> habitos;

    @Field("dental_history")
    private String antecedentesOdontologicos;

    @Field("pregnancy")
    private boolean embarazo;

    @Field("medical_alerts")
    private String alertasMedicas;

    private String comentarios;

    @Field("last_modified_by")
    private String usuarioUltimaModificacion;
    @Field("last_modified_at")
    private LocalDateTime fechaUltimaModificacion;
}
