package com.docquintero.consultorio.config;

import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.documentos.model.Documento;
import com.docquintero.consultorio.documentos.model.DocumentoClinico;
import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.model.Odontograma;
import com.docquintero.consultorio.historiaclinica.model.Periodontograma;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.service.ResumenHistoriaService;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.security.CsfleArchivos;
import com.docquintero.consultorio.security.EncryptionService;
import com.mongodb.MongoNamespace;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.mapping.PersistentProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MigracionModeloDatosService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigracionModeloDatosService.class);
    static final String SUFIJO_RESPALDO = "_premigracion";

    @Autowired
    private MongoTemplate mongo;

    @Autowired
    private EncryptionService cifradoAnterior;

    @Autowired
    private CsfleArchivos csfleArchivos;

    @Autowired
    private GridFsTemplate gridFs;

    @Autowired
    private ResumenHistoriaService resumen;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Map<String, Integer> r = migrar();
            int total = r.values().stream().mapToInt(Integer::intValue).sum();
            if (total > 0) {
                log.info("Migración al modelo del Anexo 8 con CSFLE: {}", r);
            }
        } catch (RuntimeException e) {
            log.error("La migración al modelo de datos no se completó; se reintentará en el próximo arranque", e);
        }
        try {
            crearIndices();
        } catch (RuntimeException e) {
            log.error("No se pudieron crear todos los índices", e);
        }
    }

    public Map<String, Integer> migrar() {
        Map<String, Integer> r = new LinkedHashMap<>();
        r.put("users", migrarUsuarios());
        r.put("working_hours", migrarHorarios());
        r.put("patients", migrarPacientes());
        r.put("appointments", mover("citas", Cita.class, this::prepararCita));
        r.put("clinical_records", mover("historias_clinicas", HistoriaClinica.class, this::prepararHistoria));
        r.put("clinical_evolutions", mover("evoluciones", Evolucion.class, this::prepararEvolucion));
        r.put("odontogram_versions", mover("odontogramas", Odontograma.class, null));
        r.put("periodontograms", mover("periodontogramas", Periodontograma.class, null));
        r.put("treatment_plans", mover("planes_tratamiento", PlanTratamiento.class, null));
        r.put("documents", mover("documentos", Documento.class, null));
        r.put("clinical_documents", mover("documentos_clinicos", DocumentoClinico.class, null));
        int resumenes = (r.get("clinical_records") + r.get("clinical_evolutions") + r.get("odontogram_versions")
                + r.get("treatment_plans")) > 0 ? recalcularResumenes() : 0;
        r.put("resumenes", resumenes);
        r.put("archivos", recifrarArchivos());
        r.values().removeIf(v -> v == 0);
        return r;
    }

    private int migrarUsuarios() {
        MongoCollection<Document> coll = mongo.getCollection("users");
        int n = 0;
        for (Document d : coll.find(new Document("$or", List.of(
                new Document("password", new Document("$exists", true)),
                new Document("roles", new Document("$exists", true)))))) {
            Object roles = d.remove("roles");
            renombrar(d, Usuario.class);
            if (!d.containsKey("role") && roles instanceof Collection<?> lista) {
                Set<Rol> set = EnumSet.noneOf(Rol.class);
                for (Object o : lista) {
                    try {
                        set.add(Rol.valueOf(String.valueOf(o)));
                    } catch (IllegalArgumentException ignored) {

                    }
                }
                Rol rol = Usuario.rolPrincipal(set);
                if (rol != null) d.put("role", rol.name());
            }
            coll.replaceOne(new Document("_id", d.get("_id")), d);
            n++;
        }
        return n;
    }

    private int migrarHorarios() {
        if (!mongo.collectionExists("horarios_atencion")) return 0;
        int n = 0;
        for (Document h : mongo.getCollection("horarios_atencion").find()) {
            String odontologoId = h.getString("odontologoId");
            List<Document> franjas = h.getList("franjas", Document.class, List.of());
            List<Document> working = new ArrayList<>();
            for (Document f : franjas) {
                try {
                    int dia = java.time.DayOfWeek.valueOf(f.getString("dia")).getValue();
                    working.add(new Document("weekday", dia)
                            .append("start_time", hora(f.get("inicio")))
                            .append("end_time", hora(f.get("fin")))
                            .append("slot_minutes", 30));
                } catch (RuntimeException e) {
                    log.warn("Franja de horario no válida para {}: {}", odontologoId, f.toJson());
                }
            }
            if (odontologoId != null && !working.isEmpty()) {
                Object id = ObjectId.isValid(odontologoId) ? new ObjectId(odontologoId) : odontologoId;
                mongo.getCollection("users").updateOne(new Document("_id", id),
                        new Document("$set", new Document("professional.working_hours", working)));
                n++;
            }
        }
        respaldar("horarios_atencion");
        return n;
    }

    private int migrarPacientes() {
        MongoCollection<Document> coll = mongo.getCollection("patients");
        int n = 0;
        for (Document d : coll.find(new Document("identificationNumber", new Document("$exists", true)))) {
            Paciente p = new Paciente();
            p.setId(d.get("_id").toString());
            p.setIdentificationNumber(d.getString("identificationNumber"));
            p.setTipoDocumento(d.getString("tipoDocumento"));
            p.setFirstName(d.getString("firstName"));
            p.setLastName(d.getString("lastName"));
            p.setNombreSocial(d.getString("nombreSocial"));
            p.setBirthDate(fecha(d.get("birthDate")));
            p.setSexo(d.getString("sexo"));
            p.setGenero(d.getString("genero"));
            p.setEmail(d.getString("email"));
            p.setPhone(d.getString("phone"));
            p.setTelefonoFijo(d.getString("telefonoFijo"));
            p.setAddress(d.getString("address"));
            p.setCiudad(d.getString("ciudad"));
            p.setDepartamento(d.getString("departamento"));
            p.setBloodType(d.getString("bloodType"));
            p.setAllergies(d.getString("allergies"));
            p.setChronicDiseases(d.getString("chronicDiseases"));
            p.setCurrentMedications(d.getString("currentMedications"));
            p.setInsurance(d.getString("insurance"));
            p.setInsuranceNumber(d.getString("insuranceNumber"));
            p.setOcupacion(d.getString("ocupacion"));
            p.setEmpleador(d.getString("empleador"));
            p.setTipoPaciente(d.getString("tipoPaciente"));
            p.setComoNosConocio(d.getString("comoNosConocio"));
            p.setObservaciones(d.getString("observaciones"));
            if (d.get("acudiente") instanceof Document a) {
                p.setAcudiente(new Paciente.Acudiente(a.getString("nombre"), a.getString("identificacion"),
                        a.getString("parentesco"), a.getString("telefono")));
            }
            p.setActive(d.get("active") == null || Boolean.TRUE.equals(d.getBoolean("active")));
            p.setCreatedAt(fechaHora(d.get("createdAt")));
            p.setUpdatedAt(fechaHora(d.get("updatedAt")));
            p.actualizarBusqueda();

            Document nuevo = new Document();
            mongo.getConverter().write(p, nuevo);
            nuevo.put("_id", d.get("_id"));
            coll.replaceOne(new Document("_id", d.get("_id")), nuevo);
            n++;
        }
        return n;
    }

    @FunctionalInterface
    interface Preparar<T> {
        void aplicar(Document original, T entidad);
    }

    <T> int mover(String antigua, Class<T> tipo, Preparar<T> preparar) {
        if (!mongo.collectionExists(antigua)) return 0;
        String nueva = mongo.getCollectionName(tipo);
        MongoCollection<Document> destino = mongo.getCollection(nueva);
        int n = 0, errores = 0;
        for (Document original : mongo.getCollection(antigua).find()) {
            try {
                Document d = Document.parse(original.toJson());
                d.put("_id", original.get("_id"));
                restaurarTipos(original, d);
                d.remove("_class");
                renombrar(d, tipo);
                destino.replaceOne(new Document("_id", d.get("_id")), d, new ReplaceOptions().upsert(true));
                T entidad = mongo.findById(original.get("_id"), tipo);
                if (entidad == null) continue;
                descifrarFormatoAnterior(entidad);
                if (preparar != null) preparar.aplicar(original, entidad);
                mongo.save(entidad);
                n++;
            } catch (RuntimeException e) {
                errores++;
                log.error("No se pudo migrar el documento {} de {}", original.get("_id"), antigua, e);
            }
        }
        if (errores == 0) {
            respaldar(antigua);
        }
        return n;
    }

    private void prepararCita(Document original, Cita cita) {
        if (cita.getPatientName() == null && cita.getPacienteId() != null) {
            Paciente p = mongo.findById(cita.getPacienteId(), Paciente.class);
            if (p != null) {
                String nombre = ((p.getFirstName() == null ? "" : p.getFirstName()) + " "
                        + (p.getLastName() == null ? "" : p.getLastName())).trim();
                cita.setPatientName(nombre.isEmpty() ? null : nombre);
            }
        }
    }

    private void prepararHistoria(Document original, HistoriaClinica hc) {
        if (hc.getOpenedAt() == null) hc.setOpenedAt(hc.getCreatedAt());
        if (original.get("anamnesis") instanceof Document a && a.getString("motivoConsulta") != null) {
            String motivo = cifradoAnterior.decrypt(a.getString("motivoConsulta"));
            hc.setChiefComplaint(motivo);
            if (hc.getAnamnesis() != null) hc.getAnamnesis().setMotivoConsulta(motivo);
        }
    }

    private void prepararEvolucion(Document original, Evolucion e) {
        if (original.getString("diagnostico") != null) {
            e.setDiagnostico(cifradoAnterior.decrypt(original.getString("diagnostico")));
        }
        if (original.getString("piezasDentales") != null) {
            e.setPiezasDentales(original.getString("piezasDentales"));
        }
    }

    private int recalcularResumenes() {
        int n = 0;
        for (Document ref : mongo.getCollection(mongo.getCollectionName(HistoriaClinica.class)).find()
                .projection(new Document("_id", 1))) {
            HistoriaClinica hc;
            try {
                hc = mongo.findById(ref.get("_id"), HistoriaClinica.class);
            } catch (RuntimeException e) {
                log.error("No se pudo leer la historia clínica {} para recalcular su resumen", ref.get("_id"), e);
                continue;
            }
            if (hc == null) continue;
            List<Evolucion> evoluciones = mongo.find(Query.query(Criteria.where("historiaClinicaId").is(hc.getId())
                    .and("estado").ne(Evolucion.ANULADA)), Evolucion.class);
            hc.setEvolutionsCount(evoluciones.size());
            hc.setLastEvolutionAt(evoluciones.stream().map(Evolucion::getFecha).filter(f -> f != null)
                    .max(LocalDateTime::compareTo).orElse(null));
            mongo.save(hc);
            resumen.actualizarOdontograma(hc.getId());
            resumen.actualizarPlan(hc.getPacienteId());
            n++;
        }
        return n;
    }

    private int recifrarArchivos() {
        int n = 0;
        for (Documento doc : mongo.findAll(Documento.class)) {
            if (doc.getGridFsId() == null || !ObjectId.isValid(doc.getGridFsId())) continue;
            GridFSFile archivo = gridFs.findOne(Query.query(Criteria.where("_id").is(new ObjectId(doc.getGridFsId()))));
            if (archivo == null) continue;
            if (archivo.getMetadata() != null
                    && CsfleArchivos.VALOR.equals(archivo.getMetadata().getString(CsfleArchivos.METADATO))) {
                continue;
            }
            try (InputStream in = gridFs.getResource(archivo).getInputStream()) {
                byte[] claro = cifradoAnterior.decryptBytes(in.readAllBytes());
                ObjectId nuevo = gridFs.store(new ByteArrayInputStream(csfleArchivos.cifrar(claro)), archivo.getFilename(),
                        "application/octet-stream", new Document(CsfleArchivos.METADATO, CsfleArchivos.VALOR));
                doc.setGridFsId(nuevo.toHexString());
                mongo.save(doc);
                gridFs.delete(Query.query(Criteria.where("_id").is(archivo.getObjectId())));
                n++;
            } catch (IOException | RuntimeException e) {
                log.error("No se pudo volver a cifrar el archivo del documento {}", doc.getId(), e);
            }
        }
        return n;
    }

    void crearIndices() {
        indice("users", new Document("email", 1), true);
        indice("users", new Document("is_active", 1), false);

        indice("patients", new Document("document_number", 1), true);
        indice("patients", new Document("full_name_search", 1), false);
        indice("patients", new Document("is_active", 1), false);
        indice("appointments", new Document("patient_id", 1), false);
        indice("appointments", new Document("dentist_id", 1).append("start_at", 1), false);
        indice("appointments", new Document("status", 1), false);
        indice("clinical_records", new Document("patient_id", 1), true);
        indice("clinical_evolutions", new Document("clinical_record_id", 1).append("performed_at", 1), false);
        indice("odontogram_versions", new Document("clinical_record_id", 1).append("version", -1), false);
        indice("treatment_plans", new Document("patient_id", 1), false);
        indice("documents", new Document("patient_id", 1), false);

        quitarIndice("users", "active_1");
    }

    private void indice(String coleccion, Document claves, boolean unico) {
        try {
            mongo.getCollection(coleccion).createIndex(claves, new IndexOptions().unique(unico));
        } catch (RuntimeException e) {
            log.warn("No se pudo crear el índice {} en {}: {}", claves.toJson(), coleccion, e.getMessage());
        }
    }

    private void quitarIndice(String coleccion, String nombre) {
        for (Document i : mongo.getCollection(coleccion).listIndexes()) {
            if (nombre.equals(i.getString("name"))) {
                mongo.getCollection(coleccion).dropIndex(nombre);
            }
        }
    }

    void renombrar(Document d, Class<?> tipo) {
        MongoPersistentEntity<?> entidad = mongo.getConverter().getMappingContext().getPersistentEntity(tipo);
        if (entidad == null) return;
        for (MongoPersistentProperty p : entidad) {
            if (p.isIdProperty()) continue;
            String anterior = p.getName();
            String nuevo = p.getFieldName();
            Object valor = d.containsKey(nuevo) ? d.get(nuevo) : d.get(anterior);
            if (!anterior.equals(nuevo) && d.containsKey(anterior) && !d.containsKey(nuevo)) {
                d.remove(anterior);
                d.put(nuevo, valor);
            }
            if (p.isEntity() && valor instanceof Document sub) {
                renombrar(sub, p.getActualType());
            } else if (p.isEntity() && valor instanceof List<?> lista) {
                for (Object o : lista) {
                    if (o instanceof Document sub) renombrar(sub, p.getActualType());
                }
            }
        }
    }

    private static void restaurarTipos(Document original, Document copia) {
        for (Map.Entry<String, Object> e : original.entrySet()) {
            Object v = e.getValue();
            if (v instanceof Date || v instanceof ObjectId || v instanceof org.bson.types.Binary
                    || v instanceof org.bson.types.Decimal128) {
                copia.put(e.getKey(), v);
            } else if (v instanceof Document sub && copia.get(e.getKey()) instanceof Document subCopia) {
                restaurarTipos(sub, subCopia);
            } else if (v instanceof List<?> lista && copia.get(e.getKey()) instanceof List<?> listaCopia
                    && lista.size() == listaCopia.size()) {
                for (int i = 0; i < lista.size(); i++) {
                    if (lista.get(i) instanceof Document sub && listaCopia.get(i) instanceof Document subCopia) {
                        restaurarTipos(sub, subCopia);
                    } else if (lista.get(i) instanceof Date || lista.get(i) instanceof ObjectId) {
                        @SuppressWarnings("unchecked")
                        List<Object> mutable = (List<Object>) listaCopia;
                        mutable.set(i, lista.get(i));
                    }
                }
            }
        }
    }

    void descifrarFormatoAnterior(Object objeto) {
        descifrar(objeto, 0);
    }

    private void descifrar(Object objeto, int profundidad) {
        if (objeto == null || profundidad > 6) return;
        if (objeto instanceof Collection<?> c) {
            for (Object o : c) descifrar(o, profundidad + 1);
            return;
        }
        if (!objeto.getClass().getName().startsWith("com.docquintero")) return;
        for (Class<?> k = objeto.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(objeto);
                    if (v instanceof String s && cifradoAnterior.isEncrypted(s)) {
                        f.set(objeto, cifradoAnterior.decrypt(s));
                    } else if (v instanceof List<?> lista && !lista.isEmpty() && lista.get(0) instanceof String) {
                        @SuppressWarnings("unchecked")
                        List<String> textos = (List<String>) lista;
                        List<String> claros = new ArrayList<>();
                        for (String s : textos) claros.add(s != null && cifradoAnterior.isEncrypted(s) ? cifradoAnterior.decrypt(s) : s);
                        f.set(objeto, claros);
                    } else {
                        descifrar(v, profundidad + 1);
                    }
                } catch (IllegalAccessException | RuntimeException e) {
                    if (e instanceof IllegalStateException ise) throw ise;
                }
            }
        }
    }

    private void respaldar(String coleccion) {
        String db = mongo.getDb().getName();
        String respaldo = coleccion + SUFIJO_RESPALDO;
        if (mongo.collectionExists(respaldo)) {
            respaldo = respaldo + "_" + System.currentTimeMillis();
        }
        mongo.getCollection(coleccion).renameCollection(new MongoNamespace(db, respaldo));
        log.info("Colección {} migrada; respaldo en {}", coleccion, respaldo);
    }

    private static String hora(Object v) {
        if (v instanceof Date d) {
            return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()).toLocalTime().toString();
        }
        return String.valueOf(v);
    }

    private static LocalDate fecha(Object v) {
        if (v instanceof Date d) return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()).toLocalDate();
        if (v instanceof String s && !s.isBlank()) return LocalDate.parse(s.substring(0, 10));
        return null;
    }

    private static LocalDateTime fechaHora(Object v) {
        if (v instanceof Date d) return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault());
        return null;
    }

    @SuppressWarnings("unused")
    private static boolean esEntidad(PersistentProperty<?> p) {
        return p.isEntity();
    }
}
