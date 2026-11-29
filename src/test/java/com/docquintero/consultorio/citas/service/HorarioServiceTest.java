package com.docquintero.consultorio.citas.service;

import com.docquintero.consultorio.citas.model.HorarioAtencion;
import com.docquintero.consultorio.citas.model.HorarioAtencion.Franja;
import com.docquintero.consultorio.citas.repo.HorarioAtencionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HorarioServiceTest {

    @Mock
    private HorarioAtencionRepository repo;

    @InjectMocks
    private HorarioService service;

    private static LocalDateTime proximo(DayOfWeek dia, int hora, int minuto) {
        return LocalDate.now().with(TemporalAdjusters.next(dia)).atTime(hora, minuto);
    }

    @Test
    void sinHorarioGuardadoSeUsaElPorDefecto() {
        when(repo.findByOdontologoId("odo1")).thenReturn(Optional.empty());

        assertTrue(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.MONDAY, 8, 0), proximo(DayOfWeek.MONDAY, 8, 30)));
        assertTrue(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.SATURDAY, 11, 30), proximo(DayOfWeek.SATURDAY, 12, 0)));
        assertFalse(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.MONDAY, 12, 0), proximo(DayOfWeek.MONDAY, 12, 30)),
                "Hora de almuerzo");
        assertFalse(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.MONDAY, 11, 45), proximo(DayOfWeek.MONDAY, 12, 15)),
                "La cita debe caber completa en la franja");
        assertFalse(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.SUNDAY, 9, 0), proximo(DayOfWeek.SUNDAY, 9, 30)),
                "Domingo no hay atención");
    }

    @Test
    void usaElHorarioGuardadoDelOdontologo() {
        when(repo.findByOdontologoId("odo1")).thenReturn(Optional.of(HorarioAtencion.builder().odontologoId("odo1")
                .franjas(List.of(new Franja(DayOfWeek.SUNDAY, LocalTime.of(9, 0), LocalTime.of(11, 0)))).build()));

        assertTrue(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.SUNDAY, 9, 0), proximo(DayOfWeek.SUNDAY, 9, 30)));
        assertFalse(service.estaDentroDeHorario("odo1", proximo(DayOfWeek.MONDAY, 9, 0), proximo(DayOfWeek.MONDAY, 9, 30)));
    }

    @Test
    void guardarRechazaFranjasInvalidasOCruzadas() {
        assertThrows(IllegalArgumentException.class, () -> service.guardar("odo1", List.of()));
        assertThrows(IllegalArgumentException.class, () -> service.guardar("odo1",
                List.of(new Franja(DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(8, 0)))));
        assertThrows(IllegalArgumentException.class, () -> service.guardar("odo1", List.of(
                new Franja(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                new Franja(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(14, 0)))));
        verify(repo, never()).save(any());
    }

    @Test
    void guardarOrdenaYPersiste() {
        when(repo.findByOdontologoId("odo1")).thenReturn(Optional.empty());
        when(repo.save(any(HorarioAtencion.class))).thenAnswer(inv -> inv.getArgument(0));

        HorarioAtencion h = service.guardar("odo1", List.of(
                new Franja(DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(18, 0)),
                new Franja(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0))));

        assertEquals("odo1", h.getOdontologoId());
        assertEquals(DayOfWeek.MONDAY, h.getFranjas().get(0).getDia());
        assertNotNull(h.getUpdatedAt());
    }
}
