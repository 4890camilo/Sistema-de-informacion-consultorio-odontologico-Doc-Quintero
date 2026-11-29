package com.docquintero.consultorio.security;

import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.mapping.event.AfterConvertEvent;
import org.springframework.data.mongodb.core.mapping.event.BeforeSaveEvent;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class CifradoCamposEventListenerTest {

    private final EncryptionService encryption =
            new EncryptionService("clave-cifrado-pruebas-no-usar-en-produccion-0123", "");
    private final CifradoCamposEventListener listener = new CifradoCamposEventListener();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(listener, "encryptionService", encryption);
    }

    @Test
    void cifraLosCamposMarcadosDeLaEvolucionAntesDeGuardar() {
        Evolucion e = Evolucion.builder().diagnostico("Pulpitis irreversible 36").tratamiento("Endodoncia")
                .piezasDentales("36").build();
        Document doc = new Document("diagnostico", e.getDiagnostico())
                .append("tratamiento", e.getTratamiento())
                .append("piezasDentales", e.getPiezasDentales());

        listener.onBeforeSave(new BeforeSaveEvent<>(e, doc, "evoluciones"));

        assertTrue(doc.getString("diagnostico").startsWith(EncryptionService.PREFIX));
        assertFalse(doc.getString("diagnostico").contains("Pulpitis"));
        assertTrue(doc.getString("tratamiento").startsWith(EncryptionService.PREFIX));
        assertEquals("36", doc.getString("piezasDentales"), "Los campos sin @EncryptedField quedan en claro");
    }

    @Test
    void descifraLosCamposAlLeer() {
        Evolucion leida = Evolucion.builder()
                .diagnostico(encryption.encrypt("Gingivitis"))
                .tratamiento(encryption.encrypt("Profilaxis"))
                .build();

        listener.onAfterConvert(new AfterConvertEvent<>(new Document(), leida, "evoluciones"));

        assertEquals("Gingivitis", leida.getDiagnostico());
        assertEquals("Profilaxis", leida.getTratamiento());
    }
}
