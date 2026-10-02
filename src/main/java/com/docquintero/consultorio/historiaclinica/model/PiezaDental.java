package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PiezaDental {

    private Integer numeroPieza;

    private CondicionDental condicion;

    private List<String> superficiesAfectadas;

    private Map<String, CondicionDental> superficiesEstado;

    private String codigoCie10;

    private String descripcionCie10;

    private String codigoCups;

    private String descripcionCups;

    private EstadoPieza estado;

    private String notas;

    private boolean anulada;
}
