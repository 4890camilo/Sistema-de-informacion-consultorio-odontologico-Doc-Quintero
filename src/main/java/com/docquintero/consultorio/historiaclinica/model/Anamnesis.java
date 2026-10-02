package com.docquintero.consultorio.historiaclinica.model;

import com.docquintero.consultorio.security.EncryptedField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Anamnesis {
    private String motivoConsulta;

    private boolean enTratamientoMedico;
    private String detalleTratamiento;

    @EncryptedField
    private String medicamentos;

    @EncryptedField
    private String alergias;

    private List<String> enfermedadesSistemicas;

    private List<String> habitos;

    @EncryptedField
    private String antecedentesQuirurgicos;

    @EncryptedField
    private String antecedentesOdontologicos;

    private boolean embarazo;

    @EncryptedField
    private String alertasMedicas;

    private String comentarios;

    private String usuarioUltimaModificacion;
    private LocalDateTime fechaUltimaModificacion;
}
