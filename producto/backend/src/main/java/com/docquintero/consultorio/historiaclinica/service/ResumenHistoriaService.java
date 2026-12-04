package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.model.Odontograma;
import com.docquintero.consultorio.historiaclinica.model.PiezaDental;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.model.Prestacion;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import com.docquintero.consultorio.historiaclinica.repo.OdontogramaRepository;
import com.docquintero.consultorio.historiaclinica.repo.PlanTratamientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ResumenHistoriaService {

    @Autowired
    private HistoriaClinicaRepository historiaRepo;

    @Autowired
    private OdontogramaRepository odontogramaRepo;

    @Autowired
    private PlanTratamientoRepository planRepo;

    public void actualizarOdontograma(String hcId) {
        if (hcId == null) return;
        historiaRepo.findById(hcId).ifPresent(hc -> {
            Odontograma vigente = odontogramaRepo.findByHistoriaClinicaIdOrderByVersionDesc(hcId).stream()
                    .filter(Odontograma::isActivo).findFirst().orElse(null);
            hc.setCurrentOdontogram(vigente == null ? null : aResumen(vigente));
            historiaRepo.save(hc);
        });
    }

    public void actualizarPlan(String pacienteId) {
        if (pacienteId == null) return;
        historiaRepo.findByPacienteId(pacienteId).ifPresent(hc -> {
            List<HistoriaClinica.PlanItem> items = new ArrayList<>();
            for (PlanTratamiento plan : planRepo.findByPacienteIdOrderByCreatedAtDesc(pacienteId)) {
                if (!PlanTratamiento.BORRADOR.equals(plan.getEstado()) && !PlanTratamiento.ACEPTADO.equals(plan.getEstado())) {
                    continue;
                }
                if (plan.getPrestaciones() == null) continue;
                for (Prestacion p : plan.getPrestaciones()) {
                    items.add(HistoriaClinica.PlanItem.builder()
                            .procedure(p.getNombre())
                            .toothFdi(fdi(p.getPiezaDental()))
                            .status(p.getEstado())
                            .priority(items.size() + 1)
                            .build());
                }
            }
            hc.setTreatmentPlan(items);
            historiaRepo.save(hc);
        });
    }

    static HistoriaClinica.OdontogramaActual aResumen(Odontograma o) {
        List<HistoriaClinica.Tooth> dientes = new ArrayList<>();
        boolean permanentes = false, temporales = false;
        if (o.getPiezas() != null) {
            for (PiezaDental p : o.getPiezas()) {
                if (p.getNumeroPieza() == null || p.isAnulada()) continue;
                if (p.getNumeroPieza() >= 51) temporales = true; else permanentes = true;
                List<HistoriaClinica.Surface> superficies = new ArrayList<>();
                if (p.getSuperficiesEstado() != null) {
                    for (Map.Entry<String, ?> e : p.getSuperficiesEstado().entrySet()) {
                        superficies.add(new HistoriaClinica.Surface(e.getKey(), String.valueOf(e.getValue())));
                    }
                }
                dientes.add(HistoriaClinica.Tooth.builder()
                        .fdiCode(p.getNumeroPieza())
                        .status(p.getCondicion() != null ? p.getCondicion().name() : null)
                        .surfaces(superficies)
                        .notes(p.getNotas())
                        .build());
            }
        }
        String denticion = permanentes && temporales ? "MIXTA" : temporales ? "TEMPORAL" : "PERMANENTE";
        return HistoriaClinica.OdontogramaActual.builder()
                .updatedAt(o.getFechaRegistro())
                .dentition(denticion)
                .teeth(dientes)
                .build();
    }

    static Integer fdi(String pieza) {
        if (pieza == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\b([1-8][1-8])\b").matcher(pieza);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }
}
