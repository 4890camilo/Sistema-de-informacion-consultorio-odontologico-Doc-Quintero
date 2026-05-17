package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PiezaDental {
    private Integer numeroPieza;
    private CondicionDental condicion;
    private List<String> superficiesAfectadas;
    private EstadoPieza estado;
    private String notas;
    private boolean anulada;
}
