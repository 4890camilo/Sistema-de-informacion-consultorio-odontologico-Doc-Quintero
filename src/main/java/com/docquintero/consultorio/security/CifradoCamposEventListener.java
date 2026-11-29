package com.docquintero.consultorio.security;

import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.AfterConvertEvent;
import org.springframework.data.mongodb.core.mapping.event.BeforeSaveEvent;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

@Component
public class CifradoCamposEventListener extends AbstractMongoEventListener<Object> {

    @Autowired
    private EncryptionService encryptionService;

    @Override
    public void onBeforeSave(BeforeSaveEvent<Object> event) {
        Document document = event.getDocument();
        Object source = event.getSource();
        if (document == null) return;

        if (source instanceof HistoriaClinica hc && hc.getAnamnesis() != null
                && document.get("anamnesis") instanceof Document anamnesisDoc) {
            cifrarCampos(hc.getAnamnesis().getClass(), anamnesisDoc);
        } else if (source instanceof Evolucion) {
            cifrarCampos(Evolucion.class, document);
        }
    }

    @Override
    public void onAfterConvert(AfterConvertEvent<Object> event) {
        Object source = event.getSource();
        if (source instanceof HistoriaClinica hc && hc.getAnamnesis() != null) {
            descifrarCampos(hc.getAnamnesis());
        } else if (source instanceof Evolucion evolucion) {
            descifrarCampos(evolucion);
        }
    }

    private void cifrarCampos(Class<?> tipo, Document document) {
        for (Field field : tipo.getDeclaredFields()) {
            if (field.isAnnotationPresent(EncryptedField.class)
                    && document.get(field.getName()) instanceof String valor) {
                document.put(field.getName(), encryptionService.encrypt(valor));
            }
        }
    }

    private void descifrarCampos(Object objeto) {
        for (Field field : objeto.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(EncryptedField.class)) continue;
            field.setAccessible(true);
            try {
                if (field.get(objeto) instanceof String valor) {
                    field.set(objeto, encryptionService.decrypt(valor));
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("No se pudo descifrar el campo " + field.getName(), e);
            }
        }
    }
}
