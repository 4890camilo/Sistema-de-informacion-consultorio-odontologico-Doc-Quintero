package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.model.Odontograma;
import com.docquintero.consultorio.historiaclinica.model.Periodontograma;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class VinculacionHistoriaService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(VinculacionHistoriaService.class);

    @Autowired
    private MongoTemplate mongo;

    public long vincular(HistoriaClinica hc) {
        if (hc == null || hc.getId() == null || hc.getPacienteId() == null || hc.getId().equals(hc.getPacienteId())) {
            return 0;
        }
        Query delPaciente = Query.query(Criteria.where("historiaClinicaId").is(hc.getPacienteId()));
        Update aLaHistoria = new Update().set("historiaClinicaId", hc.getId());
        long odontogramas = mongo.updateMulti(delPaciente, aLaHistoria, Odontograma.class).getModifiedCount();
        long periodontogramas = mongo.updateMulti(delPaciente, aLaHistoria, Periodontograma.class).getModifiedCount();
        return odontogramas + periodontogramas;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            long total = 0;
            Query soloIds = new Query();
            soloIds.fields().include("_id").include("patient_id");
            for (Document d : mongo.find(soloIds, Document.class, mongo.getCollectionName(HistoriaClinica.class))) {
                HistoriaClinica hc = new HistoriaClinica();
                hc.setId(d.get("_id").toString());
                hc.setPacienteId(d.getString("patient_id"));
                total += vincular(hc);
            }
            if (total > 0) {
                log.info("Migración: {} odontogramas/periodontogramas asociados a su historia clínica", total);
            }
        } catch (RuntimeException e) {
            log.error("No se pudo completar la asociación de odontogramas a historias clínicas; se reintentará en el próximo arranque", e);
        }
    }
}
