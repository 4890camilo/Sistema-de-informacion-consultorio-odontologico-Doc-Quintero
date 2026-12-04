package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.dto.PeriodontogramaRequest;
import com.docquintero.consultorio.historiaclinica.dto.PeriodontogramaResponse;
import com.docquintero.consultorio.historiaclinica.model.Periodontograma;
import com.docquintero.consultorio.historiaclinica.model.RegistroPeriodontal;
import com.docquintero.consultorio.historiaclinica.repo.PeriodontogramaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PeriodontogramaServiceTest {

    @Mock
    private PeriodontogramaRepository repo;

    @Mock
    private com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository historiaRepo;

    @InjectMocks
    private PeriodontogramaService service;

    private Periodontograma periodontograma;
    private RegistroPeriodontal registro;

    @BeforeEach
    void setUp() {
        lenient().when(historiaRepo.existsById(any())).thenReturn(true);
        registro = new RegistroPeriodontal();
        registro.setNumeroPieza(11);
        registro.setAusente(false);
        registro.setProfundidadSondaje(new int[]{2, 3, 2, 3, 2, 2});
        registro.setMargenGingival(new int[]{1, 1, 0, 0, 1, 0});

        periodontograma = Periodontograma.builder()
                .id("perio1")
                .historiaClinicaId("hc1")
                .version(1)
                .fechaRegistro(LocalDateTime.now())
                .registros(List.of(registro))
                .odontologoId("odo1")
                .activo(true)
                .build();
    }

    @Test
    void testListarControles() {
        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of(periodontograma));

        List<PeriodontogramaResponse> resultado = service.listarControles("hc1");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("perio1", resultado.get(0).id());
    }

    @Test
    void testObtenerActualExitoso() {
        when(repo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc("hc1"))
                .thenReturn(Optional.of(periodontograma));

        PeriodontogramaResponse actual = service.obtenerActual("hc1");

        assertNotNull(actual);
        assertEquals("perio1", actual.id());
        assertTrue(actual.activo());
    }

    @Test
    void testObtenerActualNoExiste() {
        when(repo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc("hc1"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.obtenerActual("hc1"));
    }

    @Test
    void testCrearNuevoControlCalculoNic() {
        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of());
        when(repo.save(any(Periodontograma.class))).thenReturn(periodontograma);

        PeriodontogramaRequest request = new PeriodontogramaRequest(
                List.of(registro), "odo1"
        );

        PeriodontogramaResponse response = service.crearNuevoControl("hc1", request);

        assertNotNull(response);
        assertEquals(1, response.version());
        assertNotNull(registro.getNivelInsercion());
        assertArrayEquals(new int[]{3, 4, 2, 3, 3, 2}, registro.getNivelInsercion());
        verify(repo, times(1)).save(any(Periodontograma.class));
    }

    @Test
    void testCrearNuevoControlPiezaAusente() {
        RegistroPeriodontal ausente = new RegistroPeriodontal();
        ausente.setNumeroPieza(18);
        ausente.setAusente(true);

        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of());
        when(repo.save(any(Periodontograma.class))).thenReturn(periodontograma);

        PeriodontogramaRequest request = new PeriodontogramaRequest(
                List.of(ausente), "odo1"
        );

        PeriodontogramaResponse response = service.crearNuevoControl("hc1", request);

        assertNotNull(response);
        assertNull(ausente.getNivelInsercion());
        verify(repo, times(1)).save(any(Periodontograma.class));
    }

    @Test
    void testAnularControlExitoso() {
        when(repo.findById("perio1")).thenReturn(Optional.of(periodontograma));
        when(repo.save(any(Periodontograma.class))).thenReturn(periodontograma);

        service.anularControl("hc1", "perio1");

        assertFalse(periodontograma.isActivo());
        verify(repo, times(1)).save(periodontograma);
    }

    @Test
    void testAnularControlNoExiste() {
        when(repo.findById("none")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.anularControl("hc1", "none"));
        verify(repo, never()).save(any(Periodontograma.class));
    }

    @Test
    void testAnularControlDeOtraHistoria() {
        when(repo.findById("perio1")).thenReturn(Optional.of(periodontograma));

        assertThrows(IllegalArgumentException.class, () -> service.anularControl("hc-ajena", "perio1"));
        assertTrue(periodontograma.isActivo());
        verify(repo, never()).save(any(Periodontograma.class));
    }
}
