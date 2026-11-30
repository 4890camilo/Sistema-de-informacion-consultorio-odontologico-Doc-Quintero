package com.docquintero.consultorio.config;

import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.security.EncryptionService;
import org.bson.BsonBinarySubType;
import org.bson.Document;
import org.bson.types.Binary;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MigracionModeloDatosIntegrationTest {

    @Autowired private MongoTemplate mongo;
    @Autowired private MigracionModeloDatosService migracion;
    @Autowired private EncryptionService cifradoAnterior;

    private final ObjectId usuario = new ObjectId();
    private final ObjectId paciente = new ObjectId();
    private final ObjectId cita = new ObjectId();
    private final ObjectId historia = new ObjectId();
    private final ObjectId evolucion = new ObjectId();

    private static final List<String> ANTIGUAS = List.of("citas", "historias_clinicas", "evoluciones", "horarios_atencion");

    @BeforeEach
    @AfterEach
    void limpiar() {
        for (String c : ANTIGUAS) {
            mongo.dropCollection(c);
            mongo.dropCollection(c + MigracionModeloDatosService.SUFIJO_RESPALDO);
        }
        mongo.getCollection("users").deleteOne(new Document("_id", usuario));
        mongo.getCollection("patients").deleteOne(new Document("_id", paciente));
        mongo.getCollection("appointments").deleteOne(new Document("_id", cita));
        mongo.getCollection("clinical_records").deleteOne(new Document("_id", historia));
        mongo.getCollection("clinical_evolutions").deleteOne(new Document("_id", evolucion));
    }

    @Test
    @DisplayName("Migra usuarios, horarios, pacientes, citas, historias y evoluciones al Anexo 8 con CSFLE")
    void migraAlModeloDelAnexo8() {
        Date ahora = new Date();
        mongo.getCollection("users").insertOne(new Document("_id", usuario).append("email", "migra-odo@test.com")
                .append("nombre", "Dra. Migrada").append("password", "$2a$10$hash").append("roles", List.of("ODONTOLOGO"))
                .append("active", true).append("createdAt", ahora));
        mongo.getCollection("horarios_atencion").insertOne(new Document("odontologoId", usuario.toHexString())
                .append("franjas", List.of(new Document("dia", "MONDAY").append("inicio", "08:00").append("fin", "12:00"))));
        mongo.getCollection("patients").insertOne(new Document("_id", paciente).append("identificationNumber", "MIG-900")
                .append("tipoDocumento", "CC").append("firstName", "Laura").append("lastName", "Gómez")
                .append("phone", "3001112233").append("address", "Calle 1").append("ciudad", "Bogotá")
                .append("allergies", "penicilina, látex").append("bloodType", "O+")
                .append("acudiente", new Document("nombre", "Ana").append("telefono", "300"))
                .append("active", true).append("createdAt", ahora));
        mongo.getCollection("citas").insertOne(new Document("_id", cita).append("pacienteId", paciente.toHexString())
                .append("odontologoId", usuario.toHexString()).append("fechaHora", ahora).append("duracionMinutos", 30)
                .append("duracionBloque", 30).append("tipo", "CONSULTA_GENERAL").append("estado", "RESERVADA"));
        mongo.getCollection("historias_clinicas").insertOne(new Document("_id", historia)
                .append("pacienteId", paciente.toHexString()).append("createdAt", ahora)
                .append("anamnesis", new Document("motivoConsulta", "Dolor molar")
                        .append("alergias", cifradoAnterior.encrypt("Penicilina"))
                        .append("habitos", List.of("Bruxismo"))));
        mongo.getCollection("evoluciones").insertOne(new Document("_id", evolucion)
                .append("historiaClinicaId", historia.toHexString()).append("pacienteId", paciente.toHexString())
                .append("fecha", ahora).append("diagnostico", cifradoAnterior.encrypt("Caries K02.1"))
                .append("tratamiento", cifradoAnterior.encrypt("Resina")).append("observaciones", cifradoAnterior.encrypt("Sin novedad"))
                .append("piezasDentales", "36, 37").append("estado", "ACTIVA").append("createdAt", ahora));

        Map<String, Integer> r = migracion.migrar();
        assertTrue(r.getOrDefault("clinical_records", 0) >= 1, r.toString());

        Document u = mongo.getCollection("users").find(new Document("_id", usuario)).first();
        assertEquals("Dra. Migrada", u.getString("full_name"));
        assertEquals("$2a$10$hash", u.getString("password_hash"));
        assertEquals("ODONTOLOGO", u.getString("role"));
        assertFalse(u.containsKey("roles"));
        Document wh = u.get("professional", Document.class).getList("working_hours", Document.class).get(0);
        assertEquals(1, wh.getInteger("weekday"));
        assertEquals("08:00", wh.getString("start_time"));
        assertEquals(Rol.ODONTOLOGO, mongo.findById(usuario, Usuario.class).getRol());

        Document p = mongo.getCollection("patients").find(new Document("_id", paciente)).first();
        assertCifrado(p.get("document_number"));
        assertCifrado(p.get("medical"));
        assertCifrado(p.get("guardian"));
        assertCifrado(p.get("contact", Document.class).get("phone"));
        assertEquals("laura gomez", p.getString("full_name_search"));
        Paciente leido = mongo.findById(paciente, Paciente.class);
        assertEquals("MIG-900", leido.getIdentificationNumber());
        assertEquals("penicilina, látex", leido.getAllergies());
        assertEquals("Ana", leido.getAcudiente().getNombre());

        assertFalse(mongo.collectionExists("citas"));
        assertTrue(mongo.collectionExists("citas" + MigracionModeloDatosService.SUFIJO_RESPALDO));
        Document c = mongo.getCollection("appointments").find(new Document("_id", cita)).first();
        assertNotNull(c.get("start_at"));
        assertNotNull(c.get("end_at"));
        assertEquals(true, c.getBoolean("occupies_slot"));
        assertEquals("CONSULTA_GENERAL", c.getString("reason"));
        assertNotNull(mongo.findById(cita, Cita.class).getFechaHora());

        Document h = mongo.getCollection("clinical_records").find(new Document("_id", historia)).first();
        assertCifrado(h.get("chief_complaint"));
        assertCifrado(h.get("background"));
        assertEquals(1, h.getInteger("evolutions_count"));
        HistoriaClinica hc = mongo.findById(historia, HistoriaClinica.class);
        assertEquals("Dolor molar", hc.getAnamnesis().getMotivoConsulta());
        assertEquals("Penicilina", hc.getAnamnesis().getAlergias());
        assertEquals(List.of("Bruxismo"), hc.getAnamnesis().getHabitos());

        Document e = mongo.getCollection("clinical_evolutions").find(new Document("_id", evolucion)).first();
        assertCifrado(e.get("diagnoses"));
        assertCifrado(e.get("treatment"));
        assertCifrado(e.get("session_odontogram"));
        Evolucion ev = mongo.findById(evolucion, Evolucion.class);
        assertEquals("Caries K02.1", ev.getDiagnostico());
        assertEquals("Resina", ev.getTratamiento());
        assertEquals("36, 37", ev.getPiezasDentales());

        Map<String, Integer> otraVez = migracion.migrar();
        assertNull(otraVez.get("clinical_records"), otraVez.toString());
        assertNull(otraVez.get("patients"), otraVez.toString());
    }

    private static void assertCifrado(Object valor) {
        assertInstanceOf(Binary.class, valor, "debe guardarse cifrado con CSFLE");
        assertEquals(BsonBinarySubType.ENCRYPTED.getValue(), ((Binary) valor).getType());
    }
}
