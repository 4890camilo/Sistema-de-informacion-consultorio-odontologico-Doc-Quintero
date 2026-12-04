package com.docquintero.consultorio.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroPeriodontal {
    private Integer numeroPieza;
    private int[] profundidadSondaje;
    private int[] margenGingival;
    private int[] nivelInsercion;
    private boolean[] sangrado;
    private boolean[] placa;
    private ClaseFurca furca;
    private GradoMovilidad movilidad;
    private boolean ausente;
}
