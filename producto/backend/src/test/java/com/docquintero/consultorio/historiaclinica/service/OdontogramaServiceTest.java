package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.dto.OdontogramaRequest;
import com.docquintero.consultorio.historiaclinica.dto.OdontogramaResponse;
import com.docquintero.consultorio.historiaclinica.model.CondicionDental;
import com.docquintero.consultorio.historiaclinica.model.EstadoPieza;
import com.docquintero.consultorio.historiaclinica.model.Odontograma;
import com.docquintero.consultorio.historiaclinica.model.PiezaDental;
import com.docquintero.consultorio.historiaclinica.repo.OdontogramaRepository;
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
class OdontogramaServiceTest {

    @Mock
    private OdontogramaRepository repo;

    @Mock
    private com.docquintero.consultorio.historiaclinica.repo.HistoriaClinicaRepository historiaRepo;

    @InjectMocks
    private OdontogramaService service;

    private Odontograma odontograma;
    private PiezaDental pieza;

    @BeforeEach
    void setUp() {
        lenient().when(historiaRepo.existsById(any())).thenReturn(true);
        pieza = PiezaDental.builder()
                .numeroPieza(18)
                .condicion(CondicionDental.SANO)
                .estado(EstadoPieza.REALIZADO)
                .notas("Sin caries")
                .build();

        odontograma = Odontograma.builder()
                .id("odon1")
                .historiaClinicaId("hc1")
                .version(1)
                .fechaRegistro(LocalDateTime.now())
                .piezas(List.of(pieza))
                .observaciones("Sin hallazgos patologicos")
                .odontologoId("odo1")
                .activo(true)
                .build();
    }

    @Test
    void testListarVersiones() {
        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of(odontograma));

        List<OdontogramaResponse> resultado = service.listarVersiones("hc1");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("odon1", resultado.get(0).id());
        assertEquals(1, resultado.get(0).version());
    }

    @Test
    void testObtenerActualExitoso() {
        when(repo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc("hc1"))
                .thenReturn(Optional.of(odontograma));

        OdontogramaResponse actual = service.obtenerActual("hc1");

        assertNotNull(actual);
        assertEquals("odon1", actual.id());
        assertTrue(actual.activo());
    }

    @Test
    void testObtenerActualNoExiste() {
        when(repo.findFirstByHistoriaClinicaIdAndActivoTrueOrderByVersionDesc("hc1"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.obtenerActual("hc1"));
    }

    @Test
    void testCrearNuevaVersionInicial() {
        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of());
        when(repo.save(any(Odontograma.class))).thenReturn(odontograma);

        OdontogramaRequest request = new OdontogramaRequest(
                odontograma.getPiezas(), "Version inicial", "odo1"
        );

        OdontogramaResponse response = service.crearNuevaVersion("hc1", request);

        assertNotNull(response);
        assertEquals(1, response.version());
        verify(repo, times(1)).save(any(Odontograma.class));
    }

    @Test
    void testCrearNuevaVersionIncremental() {
        when(repo.findByHistoriaClinicaIdOrderByVersionDesc("hc1")).thenReturn(List.of(odontograma));

        Odontograma version2 = Odontograma.builder()
                .id("odon2")
                .historiaClinicaId("hc1")
                .version(2)
                .fechaRegistro(LocalDateTime.now())
                .piezas(odontograma.getPiezas())
                .observaciones("Control")
                .odontologoId("odo1")
                .activo(true)
                .build();
        when(repo.save(any(Odontograma.class))).thenReturn(version2);

        OdontogramaRequest request = new OdontogramaRequest(
                odontograma.getPiezas(), "Control", "odo1"
        );

        OdontogramaResponse response = service.crearNuevaVersion("hc1", request);

        assertNotNull(response);
        assertEquals(2, response.version());
        verify(repo, times(1)).save(any(Odontograma.class));
    }

    @Test
    void testAnularVersionExitoso() {
        when(repo.findById("odon1")).thenReturn(Optional.of(odontograma));
        when(repo.save(any(Odontograma.class))).thenReturn(odontograma);

        service.anularVersion("odon1");

        assertFalse(odontograma.isActivo());
        verify(repo, times(1)).save(odontograma);
    }

    @Test
    void testAnularVersionNoExiste() {
        when(repo.findById("none")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.anularVersion("none"));
        verify(repo, never()).save(any(Odontograma.class));
    }
}
