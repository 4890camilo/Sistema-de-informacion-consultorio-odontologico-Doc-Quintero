package com.docquintero.consultorio.security;

import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "app.security.encryption.legacy-key=" + MigracionCifradoIntegrationTest.CLAVE_ANTERIOR)
class MigracionCifradoIntegrationTest {

    static final String CLAVE_ANTERIOR = "clave-anterior-solo-para-migracion-0123456";

    @Autowired private MigracionCifradoService migracion;
    @Autowired private MongoTemplate mongo;
    @Autowired private HistoriaClinicaRepository historiaRepo;

    private final ObjectId id = new ObjectId();

    @AfterEach
    void limpiar() {
        mongo.remove(Query.query(Criteria.where("_id").is(id)), "historias_clinicas");
    }

    private static String cifradoAnterior(String texto) throws Exception {
        byte[] k = Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(CLAVE_ANTERIOR.getBytes(StandardCharsets.UTF_8)), 16);
        Cipher ecb = Cipher.getInstance("AES/ECB/PKCS5Padding");
        ecb.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(k, "AES"));
        return "ENC:" + Base64.getEncoder().encodeToString(ecb.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("Una historia con datos ENC: queda cifrada con GCM y se lee igual")
    void migraDeEcbAGcm() throws Exception {
        mongo.insert(new Document("_id", id).append("pacienteId", "migr-test-paciente")
                .append("anamnesis", new Document("motivoConsulta", "Control")
                        .append("alergias", cifradoAnterior("Penicilina"))
                        .append("medicamentos", cifradoAnterior("Losartan"))), "historias_clinicas");

        assertTrue(migracion.migrar() >= 1);

        Document guardado = mongo.findById(id, Document.class, "historias_clinicas");
        Document anamnesis = (Document) guardado.get("anamnesis");
        assertTrue(anamnesis.getString("alergias").startsWith(EncryptionService.PREFIX), "Debe quedar en formato GCM");
        assertTrue(anamnesis.getString("medicamentos").startsWith(EncryptionService.PREFIX));
        assertFalse(anamnesis.getString("alergias").contains("Penicilina"));

        var hc = historiaRepo.findById(id.toHexString()).orElseThrow();
        assertEquals("Penicilina", hc.getAnamnesis().getAlergias());
        assertEquals("Losartan", hc.getAnamnesis().getMedicamentos());

        assertEquals(0, migracion.migrar(), "Repetir no debe encontrar más datos en el formato anterior");
    }
}
