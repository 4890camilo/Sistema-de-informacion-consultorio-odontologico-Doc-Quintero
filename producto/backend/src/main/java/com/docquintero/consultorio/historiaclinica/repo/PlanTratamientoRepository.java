package com.docquintero.consultorio.historiaclinica.repo;

import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PlanTratamientoRepository extends MongoRepository<PlanTratamiento, String> {
    List<PlanTratamiento> findByPacienteIdOrderByCreatedAtDesc(String pacienteId);

    @org.springframework.data.mongodb.repository.Query(
            "{ 'prestaciones': { $elemMatch: { 'estado': 'REALIZADA', 'fechaRealizacion': { $gte: ?0, $lt: ?1 } } } }")
    List<PlanTratamiento> findConPrestacionesRealizadasEntre(LocalDateTime desde, LocalDateTime hasta);
}
