package com.docquintero.consultorio.citas.service;

import com.docquintero.consultorio.config.Reloj;
import com.docquintero.consultorio.citas.model.HorarioAtencion;
import com.docquintero.consultorio.citas.model.HorarioAtencion.Franja;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class HorarioService {

    public static final List<Franja> HORARIO_POR_DEFECTO = crearHorarioPorDefecto();

    @Autowired
    private UsuarioRepository usuarioRepo;

    private Optional<List<Franja>> guardadas(String odontologoId) {
        if (odontologoId == null) {
            return Optional.empty();
        }
        return usuarioRepo.findById(odontologoId)
                .map(Usuario::getProfessional)
                .map(Usuario.Professional::getWorkingHours)
                .filter(w -> w != null && !w.isEmpty())
                .map(w -> w.stream().map(HorarioService::aFranja).toList());
    }

    public List<Franja> franjasDe(String odontologoId) {
        return guardadas(odontologoId).orElse(HORARIO_POR_DEFECTO);
    }

    public HorarioAtencion obtener(String odontologoId) {
        Usuario u = odontologoId == null ? null : usuarioRepo.findById(odontologoId).orElse(null);
        return HorarioAtencion.builder()
                .odontologoId(odontologoId)
                .franjas(guardadas(odontologoId).orElse(HORARIO_POR_DEFECTO))
                .updatedAt(u != null ? u.getUpdatedAt() : null)
                .build();
    }

    public HorarioAtencion guardar(String odontologoId, List<Franja> franjas) {
        validar(franjas);
        Usuario usuario = usuarioRepo.findById(odontologoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Odontólogo no encontrado"));
        List<Franja> ordenadas = new ArrayList<>(franjas);
        ordenadas.sort(Comparator.comparing(Franja::getDia).thenComparing(Franja::getInicio));
        if (usuario.getProfessional() == null) {
            usuario.setProfessional(new Usuario.Professional());
        }
        usuario.getProfessional().setWorkingHours(ordenadas.stream().map(HorarioService::aWorkingHour)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
        usuario.setUpdatedAt(Reloj.ahora());
        usuarioRepo.save(usuario);
        return HorarioAtencion.builder().odontologoId(odontologoId).franjas(ordenadas)
                .actualizadoPor(usuarioActual()).updatedAt(usuario.getUpdatedAt()).build();
    }

    static Franja aFranja(Usuario.WorkingHour w) {
        return new Franja(DayOfWeek.of(w.getWeekday()), LocalTime.parse(w.getStartTime()), LocalTime.parse(w.getEndTime()),
                w.getSlotMinutes() > 0 ? w.getSlotMinutes() : 30);
    }

    static Usuario.WorkingHour aWorkingHour(Franja f) {
        return new Usuario.WorkingHour(f.getDia().getValue(), f.getInicio().toString(), f.getFin().toString(),
                f.getIntervaloMinutos() > 0 ? f.getIntervaloMinutos() : 30);
    }

    public boolean estaDentroDeHorario(String odontologoId, LocalDateTime inicio, LocalDateTime fin) {
        if (!inicio.toLocalDate().equals(fin.toLocalDate()) && !fin.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            return false;
        }
        DayOfWeek dia = inicio.getDayOfWeek();
        LocalTime hi = inicio.toLocalTime();
        LocalTime hf = fin.toLocalTime();
        return franjasDe(odontologoId).stream()
                .filter(f -> f.getDia() == dia)
                .anyMatch(f -> !hi.isBefore(f.getInicio()) && !hf.isAfter(f.getFin()));
    }

    static void validar(List<Franja> franjas) {
        if (franjas == null || franjas.isEmpty()) {
            throw new IllegalArgumentException("El horario debe tener al menos una franja de atención.");
        }
        for (Franja f : franjas) {
            if (f.getDia() == null || f.getInicio() == null || f.getFin() == null) {
                throw new IllegalArgumentException("Cada franja debe indicar día, hora de inicio y hora de fin.");
            }
            if (!f.getInicio().isBefore(f.getFin())) {
                throw new IllegalArgumentException("En " + f.getDia() + " la hora de inicio debe ser anterior a la de fin.");
            }
        }
        for (int i = 0; i < franjas.size(); i++) {
            for (int j = i + 1; j < franjas.size(); j++) {
                Franja a = franjas.get(i), b = franjas.get(j);
                if (a.getDia() == b.getDia() && a.getInicio().isBefore(b.getFin()) && b.getInicio().isBefore(a.getFin())) {
                    throw new IllegalArgumentException("Hay franjas que se cruzan el " + a.getDia() + ".");
                }
            }
        }
    }

    private static List<Franja> crearHorarioPorDefecto() {
        List<Franja> f = new ArrayList<>();
        for (DayOfWeek d : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)) {
            f.add(new Franja(d, LocalTime.of(8, 0), LocalTime.of(12, 0)));
            f.add(new Franja(d, LocalTime.of(14, 0), LocalTime.of(18, 0)));
        }
        f.add(new Franja(DayOfWeek.SATURDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)));
        return List.copyOf(f);
    }

    private static String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getName() != null ? auth.getName() : "sistema";
    }
}
