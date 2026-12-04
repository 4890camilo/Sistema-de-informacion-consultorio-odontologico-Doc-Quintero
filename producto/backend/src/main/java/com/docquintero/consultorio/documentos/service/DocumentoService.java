package com.docquintero.consultorio.documentos.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.documentos.model.Documento;
import com.docquintero.consultorio.documentos.model.TipoDocumento;
import com.docquintero.consultorio.documentos.repo.DocumentoRepository;
import com.docquintero.consultorio.interfaces.IDocumentoService;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.security.CsfleArchivos;
import com.docquintero.consultorio.security.EncryptionService;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class DocumentoService implements IDocumentoService {

    static final long TAMANIO_MAXIMO = 10L * 1024 * 1024;
    static final Set<String> TIPOS_PERMITIDOS = Set.of("application/pdf", "image/jpeg", "image/png");

    @Autowired
    private DocumentoRepository repo;

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired
    private GridFsTemplate gridFs;

    @Autowired
    private EncryptionService encryption;

    @Autowired
    private CsfleArchivos csfle;

    @Override
    public List<Documento> listarPorPaciente(String pacienteId) {
        return repo.findByPacienteIdAndEstadoOrderByUploadedAtDesc(pacienteId, Documento.ACTIVO);
    }

    @Override
    public Documento subir(String pacienteId, String hcId, TipoDocumento tipo, String descripcion, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar un archivo.");
        }
        if (file.getSize() > TAMANIO_MAXIMO) {
            throw new IllegalArgumentException("El archivo supera el tamaño máximo de 10 MB.");
        }
        String mime = file.getContentType();
        if (mime == null || !TIPOS_PERMITIDOS.contains(mime)) {
            throw new IllegalArgumentException("Tipo de archivo no permitido. Use PDF, JPG o PNG.");
        }
        if (pacienteId == null || !pacienteRepo.existsById(pacienteId)) {
            throw new IllegalArgumentException("El paciente indicado no existe.");
        }

        byte[] cifrado;
        try {
            cifrado = csfle.cifrar(file.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo", e);
        }
        String nombre = nombreSeguro(file.getOriginalFilename());
        ObjectId gridFsId = gridFs.store(new ByteArrayInputStream(cifrado), nombre, "application/octet-stream",
                new org.bson.Document(CsfleArchivos.METADATO, CsfleArchivos.VALOR));

        Documento doc = Documento.builder()
                .pacienteId(pacienteId)
                .historiaClinicaId(hcId)
                .nombre(nombre)
                .tipo(tipo)
                .descripcion(descripcion)
                .tamanioBytes(file.getSize())
                .mimeType(mime)
                .gridFsId(gridFsId.toHexString())
                .subidoPor(usuarioActual())
                .uploadedAt(Reloj.ahora())
                .estado(Documento.ACTIVO)
                .build();
        return repo.save(doc);
    }

    @Override
    public Archivo descargar(String id) {
        Documento doc = buscar(id);
        if (!Documento.ACTIVO.equals(doc.getEstado())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El documento fue anulado");
        }
        GridFSFile archivo = gridFs.findOne(Query.query(Criteria.where("_id").is(new ObjectId(doc.getGridFsId()))));
        if (archivo == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El contenido del documento no está disponible");
        }
        GridFsResource recurso = gridFs.getResource(archivo);
        try (InputStream in = recurso.getInputStream()) {
            byte[] datos = in.readAllBytes();
            boolean esCsfle = archivo.getMetadata() != null
                    && CsfleArchivos.VALOR.equals(archivo.getMetadata().getString(CsfleArchivos.METADATO));
            return new Archivo(doc.getNombre(), doc.getMimeType(),
                    esCsfle ? csfle.descifrar(datos) : encryption.decryptBytes(datos));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el documento", e);
        }
    }

    @Override
    public Documento anular(String id, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el motivo de la anulación.");
        }
        Documento doc = buscar(id);
        if (Documento.ANULADO.equals(doc.getEstado())) {
            throw new IllegalArgumentException("El documento ya está anulado.");
        }
        doc.setEstado(Documento.ANULADO);
        doc.setMotivoAnulacion(motivo.trim());
        doc.setAnuladoPor(usuarioActual());
        doc.setFechaAnulacion(Reloj.ahora());
        return repo.save(doc);
    }

    private Documento buscar(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
    }

    static String nombreSeguro(String original) {
        if (original == null || original.isBlank()) return "documento";
        String nombre = original.replace('\\', '/');
        nombre = nombre.substring(nombre.lastIndexOf('/') + 1);
        nombre = nombre.replaceAll("[\\p{Cntrl}\"]", "").trim();
        if (nombre.length() > 150) nombre = nombre.substring(nombre.length() - 150);
        return nombre.isEmpty() ? "documento" : nombre;
    }

    private static String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getName() != null ? auth.getName() : "sistema";
    }
}
