package com.docquintero.consultorio.interfaces;

import com.docquintero.consultorio.historiaclinica.dto.EvolucionRequest;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionResponse;

import java.util.List;

public interface IEvolucionService {
    List<EvolucionResponse> listar(String hcId);
    EvolucionResponse crear(String hcId, EvolucionRequest request);
    EvolucionResponse anular(String hcId, String evolucionId, String motivo);
}
