package com.docquintero.consultorio.security;

import com.docquintero.consultorio.historiaclinica.model.Anamnesis;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class MigracionCifradoService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigracionCifradoService.class);
    private static final Pattern FORMATO_ANTERIOR = Pattern.compile("^" + Pattern.quote(EncryptionService.LEGACY_PREFIX));

    @Autowired
    private EncryptionService encryption;

    @Autowired
    private MongoTemplate mongo;

    @Autowired
    private HistoriaClinicaRepository historiaRepo;

    @Override
    public void run(ApplicationArguments args) {
        if (!encryption.tieneClaveAnterior()) {
            return;
        }
        try {
            int migradas = migrar();
            log.info("Migración de cifrado: {} historias clínicas pasaron de AES/ECB a AES-256-GCM", migradas);
        } catch (RuntimeException e) {
            log.error("La migración de cifrado no se completó (¿LEGACY_ENCRYPTION_KEY es la clave correcta?)", e);
        }
    }

    public int migrar() {
        List<Criteria> condiciones = new ArrayList<>();
        for (Field f : Anamnesis.class.getDeclaredFields()) {
            if (f.isAnnotationPresent(EncryptedField.class)) {
                condiciones.add(Criteria.where("anamnesis." + f.getName()).regex(FORMATO_ANTERIOR));
            }
        }
        Query pendientes = Query.query(new Criteria().orOperator(condiciones.toArray(new Criteria[0])));
        pendientes.fields().include("_id");

        int migradas = 0;
        for (Document d : mongo.find(pendientes, Document.class, "historias_clinicas")) {
            String id = d.get("_id").toString();
            try {
                HistoriaClinica hc = historiaRepo.findById(id).orElse(null);
                if (hc != null) {
                    historiaRepo.save(hc);
                    migradas++;
                }
            } catch (RuntimeException e) {

                log.error("No se pudo migrar el cifrado de la historia clínica {}", id, e);
            }
        }
        return migradas;
    }
}
