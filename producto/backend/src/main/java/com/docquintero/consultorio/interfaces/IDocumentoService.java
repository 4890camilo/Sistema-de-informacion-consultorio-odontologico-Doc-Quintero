package com.docquintero.consultorio.interfaces;

import com.docquintero.consultorio.documentos.model.Documento;
import com.docquintero.consultorio.documentos.model.TipoDocumento;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IDocumentoService {

    record Archivo(String nombre, String mimeType, byte[] contenido) {}

    List<Documento> listarPorPaciente(String pacienteId);
    Documento subir(String pacienteId, String hcId, TipoDocumento tipo, String descripcion, MultipartFile file);
    Archivo descargar(String id);
    Documento anular(String id, String motivo);
}
