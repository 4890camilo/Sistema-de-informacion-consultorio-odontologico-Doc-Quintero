package com.docquintero.consultorio.documentos.repo;

import com.docquintero.consultorio.documentos.model.DocumentoClinico;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DocumentoClinicoRepository extends MongoRepository<DocumentoClinico, String> {
    List<DocumentoClinico> findByPacienteIdOrderByCreatedAtDesc(String pacienteId);
}
