package com.docquintero.consultorio.citas.repo;

import com.docquintero.consultorio.citas.model.HorarioAtencion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface HorarioAtencionRepository extends MongoRepository<HorarioAtencion, String> {
    Optional<HorarioAtencion> findByOdontologoId(String odontologoId);
}
