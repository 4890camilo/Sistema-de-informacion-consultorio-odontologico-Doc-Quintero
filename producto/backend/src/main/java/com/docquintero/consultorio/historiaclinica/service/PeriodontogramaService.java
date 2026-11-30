package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.historiaclinica.dto.PeriodontogramaRequest;
import com.docquintero.consultorio.historiaclinica.dto.PeriodontogramaResponse;
import com.docquintero.consultorio.historiaclinica.model.Periodontograma;
import com.docquintero.consultorio.historiaclinica.model.RegistroPeriodontal;
import com.docquintero.consultorio.historiaclinica.repo.PeriodontogramaRepository;
import com.docquintero.consultorio.interfaces.IPeriodontogramaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PeriodontogramaService implements IPeriodontogramaService {

    @Autowired
    private PeriodontogramaRepository repo;

    @Autowired
    private com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository historiaRepo;

    @Override
    public List<PeriodontogramaResponse> listarControles(String hcId) {
        return repo.findByHistoriaClinicaIdOrderByVersionDesc(hcId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PeriodontogramaResponse obtenerActual(String hcId) {
        return repo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc(hcId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "No hay periodontograma activo"));
    }

    @Override
    public PeriodontogramaResponse crearNuevoControl(String hcId, PeriodontogramaRequest request) {
        if (hcId == null || !historiaRepo.existsById(hcId)) {
            throw new IllegalArgumentException("La historia clínica indicada no existe. Guarde primero la historia clínica.");
        }

        for (RegistroPeriodontal registro : request.registros()) {
            if (!registro.isAusente()) {
                int[] nic = new int[6];
                for (int i = 0; i < 6; i++) {
                    nic[i] = registro.getProfundidadSondaje()[i] + registro.getMargenGingival()[i];
                }
                registro.setNivelInsercion(nic);
            }
        }

        Integer lastVersion = repo.findByHistoriaClinicaIdOrderByVersionDesc(hcId).stream()
                .findFirst()
                .map(Periodontograma::getVersion)
                .orElse(0);

        Periodontograma periodontograma = Periodontograma.builder()
                .historiaClinicaId(hcId)
                .version(lastVersion + 1)
                .fechaRegistro(Reloj.ahora())
                .registros(request.registros())
                .odontologoId(request.odontologoId())
                .activo(true)
                .build();

        return mapToResponse(repo.save(periodontograma));
    }

    @Override
    public void anularControl(String hcId, String id) {
        Periodontograma p = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Periodontograma no encontrado"));
        if (hcId == null || !hcId.equals(p.getHistoriaClinicaId())) {
            throw new IllegalArgumentException("El control periodontal no pertenece a la historia clínica indicada.");
        }
        p.setActivo(false);
        repo.save(p);
    }

    private PeriodontogramaResponse mapToResponse(Periodontograma p) {
        return new PeriodontogramaResponse(
                p.getId(), p.getHistoriaClinicaId(), p.getVersion(), p.getFechaRegistro(),
                p.getRegistros(), p.getOdontologoId(), p.isActivo()
        );
    }
}
