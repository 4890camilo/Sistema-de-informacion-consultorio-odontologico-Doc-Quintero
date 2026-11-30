package com.docquintero.consultorio.citas.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.citas.dto.CitaEstadoRequest;
import com.docquintero.consultorio.citas.dto.CitaRequest;
import com.docquintero.consultorio.citas.dto.CitaResponse;
import com.docquintero.consultorio.citas.model.Cita;
import com.docquintero.consultorio.citas.model.EstadoCita;
import com.docquintero.consultorio.citas.repo.CitaRepository;
import com.docquintero.consultorio.interfaces.ICitaService;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CitaService implements ICitaService {

    @Autowired
    private CitaRepository repo;

    @Autowired
    private PacienteRepository pacienteRepo;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private AgendaBloqueoService bloqueo;

    static final int PASO_DISPONIBILIDAD_MIN = 15;

    @Override
    public List<CitaResponse> listarTodas() {
        return repo.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CitaResponse obtenerPorId(String id) {
        return repo.findById(id).map(this::mapToResponse).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
    }

    @Override
    public List<CitaResponse> listarPorPaciente(String pacienteId) {
        return repo.findByPacienteId(pacienteId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<CitaResponse> listarPorRango(LocalDateTime desde, LocalDateTime hasta) {
        return repo.findByFechaHoraBetween(desde, hasta).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CitaResponse crear(CitaRequest request) {
        validarFechaFutura(request.fechaHora(), "No se permite agendar citas en fechas u horas anteriores a la actual.");
        return bloqueo.ejecutar(request.odontologoId(), request.fechaHora().toLocalDate(), () -> crearSinBloqueo(request));
    }

    @Override
    public CitaResponse actualizar(String id, CitaRequest request) {
        return bloqueo.ejecutar(request.odontologoId(), request.fechaHora().toLocalDate(), () -> actualizarSinBloqueo(id, request));
    }

    @Override
    public CitaResponse reprogramar(String id, LocalDateTime nuevaFechaHora) {
        validarFechaFutura(nuevaFechaHora, "No se permite reprogramar citas a fechas u horas anteriores a la actual.");
        String odontologoId = repo.findById(id).map(Cita::getOdontologoId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
        return bloqueo.ejecutar(odontologoId, nuevaFechaHora.toLocalDate(), () -> reprogramarSinBloqueo(id, nuevaFechaHora));
    }

    private CitaResponse crearSinBloqueo(CitaRequest request) {
        LocalDateTime inicio = request.fechaHora();
        validarFechaFutura(inicio, "No se permite agendar citas en fechas u horas anteriores a la actual.");
        validarPacienteExiste(request.pacienteId());
        int duracion = duracionEfectiva(request.duracionBloque(), request.duracionMinutos());
        validarDentroDeHorario(request.odontologoId(), inicio, duracion);
        validarSinCruces(null, request.odontologoId(), inicio, duracion);

        Cita cita = Cita.builder()
                .pacienteId(request.pacienteId())
                .patientName(nombrePaciente(request.pacienteId()))
                .createdBy(usuarioActual())
                .odontologoId(request.odontologoId())
                .fechaHora(request.fechaHora())
                .duracionMinutos(request.duracionMinutos())
                .duracionBloque(request.duracionBloque())
                .tipo(request.tipo())
                .estado(EstadoCita.RESERVADA)
                .notas(request.notas())
                .comentarioInterno(request.comentarioInterno())
                .notificarPaciente(request.notificarPaciente())
                .historialEstados(new java.util.ArrayList<>(List.of(new Cita.EstadoHistorial(EstadoCita.RESERVADA, usuarioActual(), Reloj.ahora()))))
                .createdAt(Reloj.ahora())
                .updatedAt(Reloj.ahora())
                .build();
        return mapToResponse(repo.save(cita));
    }

    private CitaResponse actualizarSinBloqueo(String id, CitaRequest request) {
        Cita cita = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
        int duracion = duracionEfectiva(request.duracionBloque(), request.duracionMinutos());
        boolean cambiaHorario = !request.fechaHora().equals(cita.getFechaHora())
                || !request.odontologoId().equals(cita.getOdontologoId())
                || duracion != duracionEfectiva(cita.getDuracionBloque(), cita.getDuracionMinutos());
        if (!request.fechaHora().equals(cita.getFechaHora())) {
            validarFechaFutura(request.fechaHora(), "No se permite mover citas a fechas u horas anteriores a la actual.");
        }
        if (cambiaHorario) {
            validarDentroDeHorario(request.odontologoId(), request.fechaHora(), duracion);
        }
        validarSinCruces(id, request.odontologoId(), request.fechaHora(), duracion);

        cita.setOdontologoId(request.odontologoId());
        cita.setFechaHora(request.fechaHora());
        cita.setDuracionMinutos(request.duracionMinutos());
        cita.setDuracionBloque(request.duracionBloque());
        cita.setTipo(request.tipo());
        cita.setNotas(request.notas());
        cita.setComentarioInterno(request.comentarioInterno());
        cita.setNotificarPaciente(request.notificarPaciente());
        cita.setUpdatedAt(Reloj.ahora());
        return mapToResponse(repo.save(cita));
    }

    private CitaResponse reprogramarSinBloqueo(String id, LocalDateTime nuevaFechaHora) {
        validarFechaFutura(nuevaFechaHora, "No se permite reprogramar citas a fechas u horas anteriores a la actual.");
        Cita cita = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
        int duracion = duracionEfectiva(cita.getDuracionBloque(), cita.getDuracionMinutos());
        validarDentroDeHorario(cita.getOdontologoId(), nuevaFechaHora, duracion);
        validarSinCruces(id, cita.getOdontologoId(), nuevaFechaHora, duracion);

        cita.setRescheduledFrom(cita.getFechaHora());
        cita.setFechaHora(nuevaFechaHora);
        cita.setEstado(EstadoCita.REPROGRAMADA);

        List<Cita.EstadoHistorial> historial = cita.getHistorialEstados();
        if (historial == null) {
            historial = new java.util.ArrayList<>();
        }
        historial.add(new Cita.EstadoHistorial(EstadoCita.REPROGRAMADA, usuarioActual(), Reloj.ahora()));
        cita.setHistorialEstados(historial);
        cita.setUpdatedAt(Reloj.ahora());
        return mapToResponse(repo.save(cita));
    }

    @Override
    public List<LocalDateTime> disponibilidad(String odontologoId, java.time.LocalDate fecha, int duracionMinutos) {
        if (odontologoId == null || odontologoId.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el odontólogo.");
        }
        if (duracionMinutos <= 0 || duracionMinutos > 480) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 480 minutos.");
        }
        List<Cita> ocupadas = repo.findByFechaHoraBetween(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay()).stream()
                .filter(c -> c.getEstado() != EstadoCita.ANULADA)
                .filter(c -> odontologoId.equals(c.getOdontologoId()))
                .toList();
        LocalDateTime ahora = Reloj.ahora();
        List<LocalDateTime> libres = new java.util.ArrayList<>();
        for (com.docquintero.consultorio.citas.model.HorarioAtencion.Franja f : horarioService.franjasDe(odontologoId)) {
            if (f.getDia() != fecha.getDayOfWeek()) continue;
            for (LocalDateTime t = fecha.atTime(f.getInicio());
                 !t.plusMinutes(duracionMinutos).isAfter(fecha.atTime(f.getFin()));
                 t = t.plusMinutes(PASO_DISPONIBILIDAD_MIN)) {
                LocalDateTime inicio = t, fin = t.plusMinutes(duracionMinutos);
                boolean cruza = ocupadas.stream().anyMatch(c -> {
                    LocalDateTime cFin = c.getFechaHora().plusMinutes(duracionEfectiva(c.getDuracionBloque(), c.getDuracionMinutos()));
                    return inicio.isBefore(cFin) && fin.isAfter(c.getFechaHora());
                });
                if (!cruza && inicio.isAfter(ahora)) {
                    libres.add(inicio);
                }
            }
        }
        libres.sort(null);
        return libres;
    }

    @Override
    public List<com.docquintero.consultorio.citas.dto.IntervaloAgenda> agendaDelDia(String odontologoId, java.time.LocalDate fecha) {
        if (odontologoId == null || odontologoId.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el odontólogo.");
        }
        List<Cita> ocupadas = repo.findByFechaHoraBetween(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay()).stream()
                .filter(c -> c.getEstado() != EstadoCita.ANULADA)
                .filter(c -> odontologoId.equals(c.getOdontologoId()))
                .toList();
        LocalDateTime ahora = Reloj.ahora();
        List<com.docquintero.consultorio.citas.dto.IntervaloAgenda> intervalos = new java.util.ArrayList<>();
        for (com.docquintero.consultorio.citas.model.HorarioAtencion.Franja f : horarioService.franjasDe(odontologoId)) {
            if (f.getDia() != fecha.getDayOfWeek()) continue;
            int paso = f.getIntervaloMinutos() > 0 ? f.getIntervaloMinutos() : 30;
            for (LocalDateTime t = fecha.atTime(f.getInicio());
                 !t.plusMinutes(paso).isAfter(fecha.atTime(f.getFin()));
                 t = t.plusMinutes(paso)) {
                LocalDateTime inicio = t, fin = t.plusMinutes(paso);
                boolean ocupado = ocupadas.stream().anyMatch(c -> inicio.isBefore(c.getFechaHora().plusMinutes(c.duracionEfectiva()))
                        && fin.isAfter(c.getFechaHora()));
                String estado = ocupado ? com.docquintero.consultorio.citas.dto.IntervaloAgenda.OCUPADO
                        : !inicio.isAfter(ahora) ? com.docquintero.consultorio.citas.dto.IntervaloAgenda.PASADO
                        : com.docquintero.consultorio.citas.dto.IntervaloAgenda.LIBRE;
                intervalos.add(new com.docquintero.consultorio.citas.dto.IntervaloAgenda(inicio, fin, estado));
            }
        }
        intervalos.sort(java.util.Comparator.comparing(com.docquintero.consultorio.citas.dto.IntervaloAgenda::inicio));
        return intervalos;
    }

    private void validarDentroDeHorario(String odontologoId, LocalDateTime inicio, int duracion) {
        if (!horarioService.estaDentroDeHorario(odontologoId, inicio, inicio.plusMinutes(duracion))) {
            throw new IllegalArgumentException("La cita queda fuera del horario de atención del odontólogo. "
                    + "Consulte la disponibilidad para elegir otro horario.");
        }
    }

    private static String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getName() != null ? auth.getName() : "sistema";
    }

    private void validarFechaFutura(LocalDateTime fecha, String mensaje) {
        if (fecha == null || fecha.isBefore(Reloj.ahora())) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void validarPacienteExiste(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank() || !pacienteRepo.existsById(pacienteId)) {
            throw new IllegalArgumentException("El paciente indicado no existe. Regístrelo antes de agendar la cita.");
        }
    }

    private static int duracionEfectiva(Integer bloque, Integer minutos) {
        if (bloque != null && bloque > 0) return bloque;
        if (minutos != null && minutos > 0) return minutos;
        return 30;
    }

    private void validarSinCruces(String citaIdExcluida, String odontologoId, LocalDateTime inicio, int duracion) {
        LocalDateTime fin = inicio.plusMinutes(duracion);

        List<Cita> candidatas = repo.findByFechaHoraBetween(inicio.toLocalDate().atStartOfDay(), fin);
        for (Cita c : candidatas) {
            if (c.getEstado() == EstadoCita.ANULADA) continue;
            if (c.getId() != null && c.getId().equals(citaIdExcluida)) continue;
            if (c.getOdontologoId() == null || !c.getOdontologoId().equals(odontologoId)) continue;

            LocalDateTime cInicio = c.getFechaHora();
            LocalDateTime cFin = cInicio.plusMinutes(duracionEfectiva(c.getDuracionBloque(), c.getDuracionMinutos()));
            if (inicio.isBefore(cFin) && fin.isAfter(cInicio)) {
                throw new IllegalArgumentException("Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de "
                        + cInicio.toLocalTime() + " a " + cFin.toLocalTime() + ". Por favor seleccione otro horario.");
            }
        }
    }

    @Override
    public CitaResponse cambiarEstado(String id, CitaEstadoRequest request) {
        Cita cita = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
        if (cita.getEstado() == EstadoCita.ANULADA) {
            throw new IllegalArgumentException("La cita está anulada y no se puede cambiar su estado.");
        }
        if (request.estado() == EstadoCita.ANULADA) {
            throw new IllegalArgumentException("Para anular una cita use la opción Anular.");
        }

        List<Cita.EstadoHistorial> historial = cita.getHistorialEstados();
        if (historial == null) {
            historial = new java.util.ArrayList<>();
        }
        historial.add(new Cita.EstadoHistorial(request.estado(), usuarioActual(), Reloj.ahora()));

        cita.setEstado(request.estado());
        cita.setHistorialEstados(historial);
        cita.setUpdatedAt(Reloj.ahora());
        return mapToResponse(repo.save(cita));
    }

    @Override
    public void cancelar(String id) {
        cancelar(id, null);
    }

    @Override
    public void cancelar(String id, String motivo) {
        Cita cita = repo.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Cita no encontrada"));
        if (cita.getEstado() == EstadoCita.ANULADA) {
            throw new IllegalArgumentException("La cita ya está anulada.");
        }
        cita.setEstado(EstadoCita.ANULADA);
        cita.setCancellation(new Cita.Cancellation(motivo == null || motivo.isBlank() ? null : motivo.trim(),
                Reloj.ahora(), usuarioActual()));

        List<Cita.EstadoHistorial> historial = cita.getHistorialEstados();
        if (historial == null) {
            historial = new java.util.ArrayList<>();
        }
        historial.add(new Cita.EstadoHistorial(EstadoCita.ANULADA, usuarioActual(), Reloj.ahora()));
        cita.setHistorialEstados(historial);

        cita.setUpdatedAt(Reloj.ahora());
        repo.save(cita);
    }

    private String nombrePaciente(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            return null;
        }
        return pacienteRepo.findById(pacienteId)
                .map(p -> ((p.getFirstName() != null ? p.getFirstName().trim() : "") + " "
                        + (p.getLastName() != null ? p.getLastName().trim() : "")).trim())
                .filter(n -> !n.isBlank())
                .orElse(null);
    }

    private CitaResponse mapToResponse(Cita cita) {
        String patientName = cita.getPatientName();
        if (patientName == null || patientName.isBlank()) {
            patientName = nombrePaciente(cita.getPacienteId());
        }
        if (patientName == null) {
            patientName = "Paciente";
        }

        return new CitaResponse(
                cita.getId(), cita.getPacienteId(), patientName, cita.getOdontologoId(),
                cita.getFechaHora(), cita.getDuracionMinutos(), cita.getDuracionBloque(),
                cita.getTipo(), cita.getEstado(), cita.getNotas(),
                cita.getComentarioInterno(), cita.isNotificarPaciente(),
                cita.getHistorialEstados(),
                cita.getCreatedAt(), cita.getUpdatedAt()
        );
    }
}
