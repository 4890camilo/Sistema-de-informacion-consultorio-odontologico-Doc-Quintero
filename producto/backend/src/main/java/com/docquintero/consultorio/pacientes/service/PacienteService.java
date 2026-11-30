package com.docquintero.consultorio.pacientes.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.interfaces.IPacienteService;
import com.docquintero.consultorio.pacientes.dto.PacienteRequest;
import com.docquintero.consultorio.pacientes.dto.PacienteResponse;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import java.util.stream.Collectors;

@Service
public class PacienteService implements IPacienteService {

    @Autowired
    private PacienteRepository repo;

    @Override
    public List<PacienteResponse> listar(String q) {
        List<Paciente> pacientes = new ArrayList<>();
        if (q != null && !q.isBlank()) {

            repo.findByIdentificationNumber(q.trim()).filter(Paciente::isActive).ifPresent(pacientes::add);
            repo.searchActive(textoLiteral(Paciente.normalizar(q)), POR_NOMBRE).stream()
                    .filter(p -> pacientes.stream().noneMatch(x -> x.getId().equals(p.getId())))
                    .forEach(pacientes::add);
        } else {
            pacientes.addAll(repo.findByActiveTrue(POR_NOMBRE));
        }
        return pacientes.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public PacienteResponse obtenerPorId(String id) {
        Paciente p = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        return mapToResponse(p);
    }

    @Override
    public PacienteResponse obtenerPorCedula(String num) {
        Paciente p = repo.findByIdentificationNumber(num).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        return mapToResponse(p);
    }

    @Override
    public PacienteResponse crear(PacienteRequest request) {
        if (request.identificationNumber() == null || request.identificationNumber().isBlank()) {
            throw new IllegalArgumentException("El número de identificación es obligatorio.");
        }
        if (request.firstName() == null || request.firstName().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (request.lastName() == null || request.lastName().isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }
        if (request.birthDate() != null && request.birthDate().isAfter(Reloj.hoy())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser posterior a la fecha actual.");
        }
        if (repo.findByIdentificationNumber(request.identificationNumber()).isPresent()) {
            throw new IllegalArgumentException("Cédula ya registrada");
        }
        Paciente p = new Paciente();
        aplicar(p, request);
        p.setActive(true);
        p.setCreatedBy(usuarioActual());
        p.setCreatedAt(Reloj.ahora());
        p.setUpdatedAt(Reloj.ahora());
        return mapToResponse(repo.save(p));
    }

    @Override
    public PacienteResponse actualizar(String id, PacienteRequest request) {
        if (request.birthDate() != null && request.birthDate().isAfter(Reloj.hoy())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser posterior a la fecha actual.");
        }
        Paciente p = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        if (request.identificationNumber() != null && !request.identificationNumber().equals(p.getIdentificationNumber())) {
            repo.findByIdentificationNumber(request.identificationNumber())
                    .filter(otro -> !otro.getId().equals(p.getId()))
                    .ifPresent(otro -> { throw new IllegalArgumentException("Cédula ya registrada"); });
        }
        aplicar(p, request);
        p.setUpdatedAt(Reloj.ahora());
        return mapToResponse(repo.save(p));
    }

    @Override
    public void desactivar(String id) {
        Paciente p = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Paciente no encontrado"));
        p.setActive(false);
        p.setUpdatedAt(Reloj.ahora());
        repo.save(p);
    }

    private static final Sort POR_NOMBRE = Sort.by("fullNameSearch");

    private static void aplicar(Paciente p, PacienteRequest request) {
        p.setIdentificationNumber(request.identificationNumber() == null ? null : request.identificationNumber().trim());
        p.setTipoDocumento(request.tipoDocumento());
        p.setFirstName(request.firstName());
        p.setLastName(request.lastName());
        p.setNombreSocial(request.nombreSocial());
        p.setBirthDate(request.birthDate());
        p.setSexo(request.sexo());
        p.setGenero(request.genero());
        p.setEmail(request.email());
        p.setPhone(request.phone());
        p.setTelefonoFijo(request.telefonoFijo());
        p.setAddress(request.address());
        p.setCiudad(request.ciudad());
        p.setDepartamento(request.departamento());
        p.setBloodType(request.bloodType());
        p.setAllergies(request.allergies());
        p.setChronicDiseases(request.chronicDiseases());
        p.setCurrentMedications(request.currentMedications());
        p.setInsurance(request.insurance());
        p.setInsuranceNumber(request.insuranceNumber());
        p.setOcupacion(request.ocupacion());
        p.setEmpleador(request.empleador());
        p.setTipoPaciente(request.tipoPaciente());
        p.setComoNosConocio(request.comoNosConocio());
        p.setObservaciones(request.observaciones());
        p.setAcudiente(request.acudiente());
        p.actualizarBusqueda();
    }

    private static String usuarioActual() {
        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    private PacienteResponse mapToResponse(Paciente p) {
        return new PacienteResponse(
                p.getId(), p.getIdentificationNumber(), p.getTipoDocumento(),
                p.getFirstName(), p.getLastName(), p.getNombreSocial(),
                p.getBirthDate(), p.getSexo(), p.getGenero(),
                p.getEmail(), p.getPhone(), p.getTelefonoFijo(),
                p.getAddress(), p.getCiudad(), p.getDepartamento(),
                p.getBloodType(), p.getAllergies(), p.getChronicDiseases(),
                p.getCurrentMedications(), p.getInsurance(), p.getInsuranceNumber(),
                p.getOcupacion(), p.getEmpleador(), p.getTipoPaciente(),
                p.getComoNosConocio(), p.getObservaciones(), p.getAcudiente(),
                p.isActive(), p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    static String textoLiteral(String q) {
        String recortado = q.length() > 100 ? q.substring(0, 100) : q;
        return recortado.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
    }
}
