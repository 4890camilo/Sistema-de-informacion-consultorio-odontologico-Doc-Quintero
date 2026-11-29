package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.dto.EvolucionRequest;
import com.docquintero.consultorio.historiaclinica.dto.EvolucionResponse;
import com.docquintero.consultorio.historiaclinica.model.Evolucion;
import com.docquintero.consultorio.historiaclinica.model.HistoriaClinica;
import com.docquintero.consultorio.historiaclinica.repo.EvolucionRepository;
import com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvolucionServiceTest {

    @Mock
    private EvolucionRepository repo;

    @Mock
    private HistoriaClinicaRepository historiaRepo;

    @InjectMocks
    private EvolucionService service;

    private HistoriaClinica hc;

    @BeforeEach
    void setUp() {
        hc = HistoriaClinica.builder().id("hc1").pacienteId("pac1").build();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "odontologo@docquintero.com", null, List.of(new SimpleGrantedAuthority("ROLE_ODONTOLOGO"))));
    }

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    private EvolucionRequest request(LocalDateTime fecha) {
        return new EvolucionRequest(fecha, "Caries oclusal 16", "Resina clase I",
                "Aislamiento relativo, grabado y adhesivo", "16", "Resina Z350", "Control en 6 meses");
    }

    @Test
    void crearGuardaUnRegistroNuevoConDiagnosticoTratamientoYProfesional() {
        when(historiaRepo.findById("hc1")).thenReturn(Optional.of(hc));
        when(repo.save(any(Evolucion.class))).thenAnswer(inv -> inv.getArgument(0));

        EvolucionResponse r = service.crear("hc1", request(null));

        ArgumentCaptor<Evolucion> captor = ArgumentCaptor.forClass(Evolucion.class);
        verify(repo).save(captor.capture());
        Evolucion guardada = captor.getValue();
        assertNull(guardada.getId(), "Cada evolución es un documento nuevo, no se sobrescribe otro");
        assertEquals("hc1", guardada.getHistoriaClinicaId());
        assertEquals("pac1", guardada.getPacienteId());
        assertEquals("odontologo@docquintero.com", guardada.getProfesionalEmail());
        assertNotNull(guardada.getFecha());
        assertEquals("Caries oclusal 16", r.diagnostico());
        assertEquals("Resina clase I", r.tratamiento());
        assertEquals(Evolucion.ACTIVA, r.estado());
    }

    @Test
    void crearRechazaFechaFutura() {
        when(historiaRepo.findById("hc1")).thenReturn(Optional.of(hc));

        assertThrows(IllegalArgumentException.class,
                () -> service.crear("hc1", request(LocalDateTime.now().plusDays(1))));
        verify(repo, never()).save(any());
    }

    @Test
    void crearFallaSiLaHistoriaNoExiste() {
        when(historiaRepo.findById("nope")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.crear("nope", request(null)));
        verify(repo, never()).save(any());
    }

    @Test
    void listarDevuelveElOrdenDelRepositorio() {
        Evolucion reciente = Evolucion.builder().id("e2").historiaClinicaId("hc1").fecha(LocalDateTime.now()).build();
        Evolucion antigua = Evolucion.builder().id("e1").historiaClinicaId("hc1").fecha(LocalDateTime.now().minusDays(30)).build();
        when(historiaRepo.findById("hc1")).thenReturn(Optional.of(hc));
        when(repo.findByHistoriaClinicaIdOrderByFechaDescCreatedAtDesc("hc1")).thenReturn(List.of(reciente, antigua));

        List<EvolucionResponse> lista = service.listar("hc1");

        assertEquals(List.of("e2", "e1"), lista.stream().map(EvolucionResponse::id).toList());
    }

    @Test
    void anularConservaElRegistroYGuardaElMotivo() {
        Evolucion e = Evolucion.builder().id("e1").historiaClinicaId("hc1").estado(Evolucion.ACTIVA)
                .diagnostico("Caries").tratamiento("Resina").build();
        when(repo.findById("e1")).thenReturn(Optional.of(e));
        when(repo.save(any(Evolucion.class))).thenAnswer(inv -> inv.getArgument(0));

        EvolucionResponse r = service.anular("hc1", "e1", "Registrada en el paciente equivocado");

        assertEquals(Evolucion.ANULADA, r.estado());
        assertEquals("Registrada en el paciente equivocado", r.motivoAnulacion());
        assertEquals("odontologo@docquintero.com", r.anuladaPor());
        assertNotNull(r.fechaAnulacion());
        assertEquals("Caries", r.diagnostico(), "El contenido clínico no se borra al anular");
        verify(repo, never()).deleteById(any());
    }

    @Test
    void anularExigeMotivo() {
        assertThrows(IllegalArgumentException.class, () -> service.anular("hc1", "e1", "  "));
        verify(repo, never()).save(any());
    }

    @Test
    void anularRechazaEvolucionDeOtraHistoria() {
        Evolucion e = Evolucion.builder().id("e1").historiaClinicaId("hc-ajena").estado(Evolucion.ACTIVA).build();
        when(repo.findById("e1")).thenReturn(Optional.of(e));

        assertThrows(IllegalArgumentException.class, () -> service.anular("hc1", "e1", "Error"));
        verify(repo, never()).save(any());
    }

    @Test
    void anularDosVecesNoSePermite() {
        Evolucion e = Evolucion.builder().id("e1").historiaClinicaId("hc1").estado(Evolucion.ANULADA).build();
        when(repo.findById("e1")).thenReturn(Optional.of(e));

        assertThrows(IllegalArgumentException.class, () -> service.anular("hc1", "e1", "Otra vez"));
        verify(repo, never()).save(any());
    }
}
