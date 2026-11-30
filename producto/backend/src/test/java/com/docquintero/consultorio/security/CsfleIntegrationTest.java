package com.docquintero.consultorio.security;

import com.docquintero.consultorio.config.CsfleConfig;
import org.bson.BsonBinary;
import org.bson.BsonBinarySubType;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Deterministic;
import static org.springframework.data.mongodb.core.EncryptionAlgorithms.AEAD_AES_256_CBC_HMAC_SHA_512_Random;

@SpringBootTest
class CsfleIntegrationTest {

    private static final String COLL = "csfle_prueba";

    @Autowired
    private MongoTemplate mongo;

    @org.springframework.data.mongodb.core.mapping.Document(COLL)
    static class Muestra {
        @Id String id;
        @Field("document_number")
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Deterministic, keyAltName = CsfleConfig.KEY_ALT_NAME)
        String documento;
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
        Interno interno;
        @ExplicitEncrypted(algorithm = AEAD_AES_256_CBC_HMAC_SHA_512_Random, keyAltName = CsfleConfig.KEY_ALT_NAME)
        List<String> alergias;
        String visible;
    }

    static class Interno {
        String grupo;
        List<String> medicamentos;
    }

    @AfterEach
    void limpiar() {
        mongo.dropCollection(COLL);
    }

    @Test
    void leeDatosAntiguosSinCifrarParaPoderMigrarlos() {
        mongo.getCollection(COLL).insertOne(new Document("_id", "antiguo")
                .append("document_number", "555")
                .append("interno", new Document("grupo", "A-").append("medicamentos", List.of("x")))
                .append("alergias", List.of("polen"))
                .append("visible", "v"));

        Muestra leida = mongo.findById("antiguo", Muestra.class);
        assertEquals("555", leida.documento);
        assertEquals("A-", leida.interno.grupo);
        assertEquals(List.of("polen"), leida.alergias);

        mongo.save(leida);
        Document crudo = mongo.getCollection(COLL).find(new Document("_id", "antiguo")).first();
        assertInstanceOf(org.bson.types.Binary.class, crudo.get("interno"), "al volver a guardar queda cifrado");
    }

    @Test
    void cifraEnLaBaseDescifraAlLeerYBuscaPorIgualdad() {
        Muestra m = new Muestra();
        m.documento = "1012331314";
        m.interno = new Interno();
        m.interno.grupo = "O+";
        m.interno.medicamentos = List.of("ibuprofeno");
        m.alergias = List.of("penicilina");
        m.visible = "texto";
        mongo.save(m);

        Document crudo = mongo.getCollection(COLL).find().first();
        assertNotNull(crudo);
        for (String campo : List.of("document_number", "interno", "alergias")) {
            Object v = crudo.get(campo);
            assertInstanceOf(org.bson.types.Binary.class, v, campo + " debe guardarse cifrado");
            assertEquals(BsonBinarySubType.ENCRYPTED.getValue(), ((org.bson.types.Binary) v).getType(), campo);
        }
        assertEquals("texto", crudo.getString("visible"));
        assertFalse(crudo.toJson().contains("1012331314"));
        assertFalse(crudo.toJson().contains("penicilina"));

        Muestra leida = mongo.findById(m.id, Muestra.class);
        assertEquals("1012331314", leida.documento);
        assertEquals("O+", leida.interno.grupo);
        assertEquals(List.of("penicilina"), leida.alergias);

        Muestra porDocumento = mongo.findOne(Query.query(Criteria.where("documento").is("1012331314")), Muestra.class);
        assertNotNull(porDocumento, "el campo determinístico debe poder buscarse por igualdad");
        assertEquals(m.id, porDocumento.id);
        assertNull(mongo.findOne(Query.query(Criteria.where("documento").is("999")), Muestra.class));
    }
}
