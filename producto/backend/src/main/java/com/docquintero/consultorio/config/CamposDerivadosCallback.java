package com.docquintero.consultorio.config;

import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.pacientes.model.Paciente;
import org.bson.Document;
import org.springframework.data.mongodb.core.mapping.event.AfterConvertCallback;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;

@Component
public class CamposDerivadosCallback implements BeforeConvertCallback<Object>, AfterConvertCallback<Object> {

    @Override
    public Object onBeforeConvert(Object entity, String collection) {
        if (entity instanceof Cita cita) {
            cita.completarCamposDerivados();
        } else if (entity instanceof Paciente paciente) {
            paciente.actualizarBusqueda();
        } else if (entity instanceof HistoriaClinica hc) {
            hc.antesDeGuardar();
        }
        return entity;
    }

    @Override
    public Object onAfterConvert(Object entity, Document document, String collection) {
        if (entity instanceof HistoriaClinica hc) {
            hc.despuesDeLeer();
        }
        return entity;
    }
}
