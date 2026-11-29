package com.docquintero.consultorio.historiaclinica.repo;

import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EvolucionRepository extends MongoRepository<Evolucion, String> {
    List<Evolucion> findByHistoriaClinicaIdOrderByFechaDescCreatedAtDesc(String historiaClinicaId);
}
