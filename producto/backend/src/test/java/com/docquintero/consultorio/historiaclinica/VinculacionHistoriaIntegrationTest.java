package com.docquintero.consultorio.historiaclinica;

import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.model.Odontograma;
import com.docquintero.consultorio.historiaclinica.model.Periodontograma;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import com.docquintero.consultorio.historiaclinica.repo.OdontogramaRepository;
import com.docquintero.consultorio.historiaclinica.repo.PeriodontogramaRepository;
import com.docquintero.consultorio.historiaclinica.service.VinculacionHistoriaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VinculacionHistoriaIntegrationTest {

    private static final String PACIENTE = "vinc-test-paciente";

    @Autowired private VinculacionHistoriaService vinculacion;
    @Autowired private HistoriaClinicaRepository historiaRepo;
    @Autowired private OdontogramaRepository odontogramaRepo;
    @Autowired private PeriodontogramaRepository periodontogramaRepo;
    @Autowired private org.springframework.data.mongodb.core.MongoTemplate mongo;

    private final List<String> odontogramas = new ArrayList<>();
    private final List<String> periodontogramas = new ArrayList<>();
    private String historiaId;

    @org.junit.jupiter.api.BeforeEach
    @AfterEach
    void limpiar() {
        odontogramas.forEach(odontogramaRepo::deleteById);
        periodontogramas.forEach(periodontogramaRepo::deleteById);
        if (historiaId != null) historiaRepo.deleteById(historiaId);
        mongo.getCollection("clinical_records").deleteMany(new org.bson.Document("patient_id", PACIENTE));
    }

    @Test
    @DisplayName("Los registros guardados con el id del paciente pasan a la historia clínica, y repetir no cambia nada")
    void reasignaYEsIdempotente() {

        odontogramas.add(odontogramaRepo.save(Odontograma.builder().historiaClinicaId(PACIENTE).version(1)
                .fechaRegistro(LocalDateTime.now()).activo(true).build()).getId());
        periodontogramas.add(periodontogramaRepo.save(Periodontograma.builder().historiaClinicaId(PACIENTE)
                .pacienteId(PACIENTE).version(1).fechaRegistro(LocalDateTime.now()).activo(true).build()).getId());

        HistoriaClinica hc = historiaRepo.save(HistoriaClinica.builder().pacienteId(PACIENTE)
                .createdAt(LocalDateTime.now()).build());
        historiaId = hc.getId();

        assertEquals(2, vinculacion.vincular(hc));
        assertEquals(hc.getId(), odontogramaRepo.findById(odontogramas.get(0)).orElseThrow().getHistoriaClinicaId());
        assertEquals(hc.getId(), periodontogramaRepo.findById(periodontogramas.get(0)).orElseThrow().getHistoriaClinicaId());
        assertTrue(odontogramaRepo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc(hc.getId()).isPresent());

        assertEquals(0, vinculacion.vincular(hc), "Ejecutar de nuevo no debe modificar nada");
    }

    @Test
    @DisplayName("Al arrancar no descifra las historias: datos ENC: sin clave anterior no detienen el servidor")
    void arranqueConDatosDelFormatoAnteriorSinClave() {

        org.bson.types.ObjectId oid = new org.bson.types.ObjectId();
        historiaId = oid.toHexString();
        mongo.insert(new org.bson.Document("_id", oid).append("patient_id", PACIENTE)
                .append("background", new org.bson.Document("alergias", "ENC:AAAAAAAAAAAAAAAAAAAAAA==")), "clinical_records");
        odontogramas.add(odontogramaRepo.save(Odontograma.builder().historiaClinicaId(PACIENTE).version(1)
                .fechaRegistro(LocalDateTime.now()).activo(true).build()).getId());

        assertDoesNotThrow(() -> vinculacion.run(null));
        assertEquals(historiaId, odontogramaRepo.findById(odontogramas.get(0)).orElseThrow().getHistoriaClinicaId());
    }
}
