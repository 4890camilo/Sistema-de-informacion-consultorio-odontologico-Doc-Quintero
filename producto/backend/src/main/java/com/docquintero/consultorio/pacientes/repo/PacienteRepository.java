package com.docquintero.consultorio.pacientes.repo;

import com.docquintero.consultorio.pacientes.model.Paciente;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends MongoRepository<Paciente, String> {

    Optional<Paciente> findByIdentificationNumber(String identificationNumber);

    @Query("{ 'full_name_search': { '$regex': ?0 }, 'is_active': { '$ne': false } }")
    List<Paciente> searchActive(String text, Sort sort);

    List<Paciente> findByActiveTrue(Sort sort);

    default List<Paciente> findByActiveTrue() {
        return findByActiveTrue(Sort.by("fullNameSearch"));
    }
}
