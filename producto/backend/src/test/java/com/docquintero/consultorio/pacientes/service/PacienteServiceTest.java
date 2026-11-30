package com.docquintero.consultorio.pacientes.service;

import com.docquintero.consultorio.pacientes.dto.PacienteRequest;
import com.docquintero.consultorio.pacientes.dto.PacienteResponse;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository repo;

    @InjectMocks
    private PacienteService service;

    private Paciente paciente;

    @BeforeEach
    void setUp() {
        paciente = Paciente.builder()
                .id("pac1")
                .identificationNumber("10203040")
                .tipoDocumento("CC")
                .firstName("Carlos")
                .lastName("Ramirez")
                .email("carlos@test.com")
                .phone("3001234567")
                .birthDate(LocalDate.of(1990, 1, 1))
                .active(true)
                .build();
    }

    @Test
    void testListarTodos() {
        when(repo.findByActiveTrue(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(paciente));

        List<PacienteResponse> result = service.listar(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Carlos", result.get(0).firstName());
        verify(repo, times(1)).findByActiveTrue(any(org.springframework.data.domain.Sort.class));
    }

    @Test
    void testListarConFiltro() {

        when(repo.findByIdentificationNumber("Carlos")).thenReturn(Optional.empty());
        when(repo.searchActive(eq("carlos"), any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(paciente));

        List<PacienteResponse> result = service.listar("Carlos");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Carlos", result.get(0).firstName());
        verify(repo, times(1)).searchActive(eq("carlos"), any(org.springframework.data.domain.Sort.class));
    }

    @Test
    void testObtenerPorIdExitoso() {
        when(repo.findById("pac1")).thenReturn(Optional.of(paciente));

        PacienteResponse response = service.obtenerPorId("pac1");

        assertNotNull(response);
        assertEquals("10203040", response.identificationNumber());
    }

    @Test
    void testObtenerPorIdNoEncontrado() {
        when(repo.findById("none")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.obtenerPorId("none"));
    }

    @Test
    void testCrearPacienteExitoso() {
        when(repo.findByIdentificationNumber("10203040")).thenReturn(Optional.empty());
        when(repo.save(any(Paciente.class))).thenReturn(paciente);

        PacienteRequest request = new PacienteRequest(
                "10203040", "CC", "Carlos", "Ramirez", null,
                LocalDate.of(1990, 1, 1), "M", "M", "carlos@test.com",
                "3001234567", null, "Calle 123", "Bogota", "Cundinamarca",
                "O+", null, null, null, "EPS Sánitas", "1234",
                "Ingeniero", "Empresa", "Particular", "Google", "Ninguna", null
        );

        PacienteResponse created = service.crear(request);

        assertNotNull(created);
        assertEquals("10203040", created.identificationNumber());
        verify(repo, times(1)).save(any(Paciente.class));
    }

    @Test
    void testCrearPacienteDuplicado() {
        when(repo.findByIdentificationNumber("10203040")).thenReturn(Optional.of(paciente));

        PacienteRequest request = new PacienteRequest(
                "10203040", "CC", "Carlos", "Ramirez", null,
                LocalDate.of(1990, 1, 1), "M", "M", "carlos@test.com",
                "3001234567", null, "Calle 123", "Bogota", "Cundinamarca",
                "O+", null, null, null, "EPS Sánitas", "1234",
                "Ingeniero", "Empresa", "Particular", "Google", "Ninguna", null
        );

        assertThrows(RuntimeException.class, () -> service.crear(request));
        verify(repo, never()).save(any(Paciente.class));
    }

    @Test
    void testDesactivarPaciente() {
        when(repo.findById("pac1")).thenReturn(Optional.of(paciente));
        when(repo.save(any(Paciente.class))).thenReturn(paciente);

        service.desactivar("pac1");

        assertFalse(paciente.isActive());
        verify(repo, times(1)).save(paciente);
    }

    @Test
    void testCrearPacienteFechaNacimientoFutura() {
        PacienteRequest request = new PacienteRequest(
                "99988877", "CC", "Carlos", "Ramirez", null,
                LocalDate.now().plusDays(1), "M", "M", "carlos@test.com",
                "3001234567", null, "Calle 123", "Bogota", "Cundinamarca",
                "O+", null, null, null, "EPS Sánitas", "1234",
                "Ingeniero", "Empresa", "Particular", "Google", "Ninguna", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("La fecha de nacimiento no puede ser posterior"));
        verify(repo, never()).save(any(Paciente.class));
    }

    @Test
    void testActualizarPacienteExitoso() {
        when(repo.findById("pac1")).thenReturn(Optional.of(paciente));
        when(repo.save(any(Paciente.class))).thenReturn(paciente);

        PacienteRequest request = new PacienteRequest(
                "10203040", "CC", "Carlos Modificado", "Ramirez", "Carlitos",
                LocalDate.of(1991, 5, 20), "M", "M", "carlos_mod@test.com",
                "3119876543", null, "Carrera 45", "Medellin", "Antioquia",
                "O+", null, null, null, "EPS Sura", "5678",
                "Abogado", "Bufete", "Particular", "Recomendado", "Ninguna", null
        );

        PacienteResponse response = service.actualizar("pac1", request);

        assertNotNull(response);
        assertEquals("Carlos Modificado", paciente.getFirstName());
        assertEquals(LocalDate.of(1991, 5, 20), paciente.getBirthDate());
        verify(repo, times(1)).save(paciente);
    }

    @Test
    void testActualizarPacienteFechaNacimientoFutura() {
        PacienteRequest request = new PacienteRequest(
                "10203040", "CC", "Carlos", "Ramirez", null,
                LocalDate.now().plusDays(2), "M", "M", "carlos@test.com",
                "3001234567", null, "Calle 123", "Bogota", "Cundinamarca",
                "O+", null, null, null, "EPS Sánitas", "1234",
                "Ingeniero", "Empresa", "Particular", "Google", "Ninguna", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.actualizar("pac1", request));
        assertTrue(ex.getMessage().contains("La fecha de nacimiento no puede ser posterior a la fecha actual"));
        verify(repo, never()).save(any(Paciente.class));
    }

    @Test
    void laBusquedaEscapaLosMetacaracteresDeExpresionesRegulares() {
        String escapado = PacienteService.textoLiteral("(a+)+$.*");
        assertEquals("\\(a\\+\\)\\+\\$\\.\\*", escapado);

        assertTrue(java.util.regex.Pattern.compile(escapado).matcher("(a+)+$.*").matches());
        assertFalse(java.util.regex.Pattern.compile(escapado).matcher("aaaa").find());
        assertEquals(100, PacienteService.textoLiteral("x".repeat(500)).length());
    }
}
