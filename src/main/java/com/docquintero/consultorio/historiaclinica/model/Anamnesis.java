package com.docquintero.consultorio.historiaclinica.model;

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

    private String medicamentos;
    private String alergias;

    private List<String> enfermedadesSistemicas;

    private List<String> habitos;

    private String antecedentesQuirurgicos;
    private String antecedentesOdontologicos;

    private boolean embarazo;

    private String alertasMedicas;

    private String comentarios;

    private String usuarioUltimaModificacion;
    private LocalDateTime fechaUltimaModificacion;
}
