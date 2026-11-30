package com.docquintero.consultorio.citas.service;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Service
public class AgendaBloqueoService {

    static final String COLECCION = "agenda_bloqueos";
    static final long VENCE_MS = 30_000;
    static final long ESPERA_MAXIMA_MS = 10_000;

    @Autowired
    private MongoTemplate mongo;

    public <T> T ejecutar(String odontologoId, LocalDate dia, Supplier<T> accion) {
        String clave = "agenda:" + odontologoId + ":" + dia;
        String dueno = UUID.randomUUID().toString();
        adquirir(clave, dueno);
        try {
            return accion.get();
        } finally {
            mongo.remove(Query.query(Criteria.where("_id").is(clave).and("dueno").is(dueno)), COLECCION);
        }
    }

    private void adquirir(String clave, String dueno) {
        long limite = System.currentTimeMillis() + ESPERA_MAXIMA_MS;
        while (true) {
            long ahora = System.currentTimeMillis();
            try {
                mongo.insert(new Document("_id", clave).append("dueno", dueno).append("venceEn", new Date(ahora + VENCE_MS)), COLECCION);
                return;
            } catch (DuplicateKeyException ocupado) {

                mongo.remove(Query.query(Criteria.where("_id").is(clave).and("venceEn").lt(new Date(ahora))), COLECCION);
            }
            if (System.currentTimeMillis() > limite) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La agenda de este odontólogo se está modificando en este momento. Intente de nuevo.");
            }
            try {
                Thread.sleep(15 + ThreadLocalRandom.current().nextInt(25));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrumpido esperando la agenda", e);
            }
        }
    }
}
