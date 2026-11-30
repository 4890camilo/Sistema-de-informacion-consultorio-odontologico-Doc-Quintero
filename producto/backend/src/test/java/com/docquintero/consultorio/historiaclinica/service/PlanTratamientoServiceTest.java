package com.docquintero.consultorio.historiaclinica.service;

import com.docquintero.consultorio.historiaclinica.dto.PlanTratamientoRequest;
import com.docquintero.consultorio.historiaclinica.dto.PlanTratamientoRequest.PrestacionRequest;
import com.docquintero.consultorio.historiaclinica.model.PlanTratamiento;
import com.docquintero.consultorio.historiaclinica.model.Prestacion;
import com.docquintero.consultorio.historiaclinica.repo.PlanTratamientoRepository;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanTratamientoServiceTest {

    @Mock
    private PlanTratamientoRepository repo;

    @Mock
    private PacienteRepository pacienteRepo;

    @InjectMocks
    private PlanTratamientoService service;

    private PlanTratamientoRequest request(double descuento) {
        return new PlanTratamientoRequest("pac1", "Fase inicial", List.of(
                new PrestacionRequest("001", "Limpieza", null, 80000.0, null),
                new PrestacionRequest("002", "Resina", "16", 120000.0, null)), descuento);
    }

    private PlanTratamiento planAceptado() {
        return PlanTratamiento.builder().id("p1").estado(PlanTratamiento.ACEPTADO)
                .presupuestoTotal(200000.0).descuento(20000.0).totalFinal(180000.0)
                .prestaciones(new ArrayList<>(List.of(
                        Prestacion.builder().nombre("Limpieza").valor(80000.0).estado(Prestacion.PENDIENTE).build(),
                        Prestacion.builder().nombre("Resina").valor(120000.0).estado(Prestacion.PENDIENTE).build())))
                .build();
    }

    @Test
    void crearCalculaLosTotalesEnElServidorYGuarda() {
        when(pacienteRepo.existsById("pac1")).thenReturn(true);
        when(repo.save(any(PlanTratamiento.class))).thenAnswer(inv -> inv.getArgument(0));

        PlanTratamiento plan = service.crear(request(20000));

        assertEquals(200000.0, plan.getPresupuestoTotal());
        assertEquals(180000.0, plan.getTotalFinal());
        assertEquals(PlanTratamiento.BORRADOR, plan.getEstado());
        assertTrue(plan.getPrestaciones().stream().allMatch(p -> Prestacion.PENDIENTE.equals(p.getEstado())));
        verify(repo).save(any(PlanTratamiento.class));
    }

    @Test
    void crearRechazaDescuentoMayorAlTotal() {
        when(pacienteRepo.existsById("pac1")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.crear(request(250000)));
        verify(repo, never()).save(any());
    }

    @Test
    void crearRechazaPacienteInexistente() {
        when(pacienteRepo.existsById("pac1")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.crear(request(0)));
    }

    @Test
    void realizarFijaElValorCobradoConElDescuentoProrrateado() {
        PlanTratamiento plan = planAceptado();
        when(repo.findById("p1")).thenReturn(Optional.of(plan));
        when(repo.save(any(PlanTratamiento.class))).thenAnswer(inv -> inv.getArgument(0));

        service.marcarRealizada("p1", 1);

        Prestacion resina = plan.getPrestaciones().get(1);
        assertEquals(Prestacion.REALIZADA, resina.getEstado());
        assertEquals(108000.0, resina.getValorCobrado(), 0.001);
        assertNotNull(resina.getFechaRealizacion());
        assertEquals(PlanTratamiento.ACEPTADO, plan.getEstado(), "Aun queda la limpieza pendiente");
    }

    @Test
    void alRealizarElUltimoProcedimientoElPlanSeFinaliza() {
        PlanTratamiento plan = planAceptado();
        plan.getPrestaciones().get(0).setEstado(Prestacion.REALIZADA);
        when(repo.findById("p1")).thenReturn(Optional.of(plan));
        when(repo.save(any(PlanTratamiento.class))).thenAnswer(inv -> inv.getArgument(0));

        service.marcarRealizada("p1", 1);

        assertEquals(PlanTratamiento.FINALIZADO, plan.getEstado());
    }

    @Test
    void noSeRealizanProcedimientosDeUnPlanEnBorrador() {
        PlanTratamiento plan = planAceptado();
        plan.setEstado(PlanTratamiento.BORRADOR);
        when(repo.findById("p1")).thenReturn(Optional.of(plan));

        assertThrows(IllegalArgumentException.class, () -> service.marcarRealizada("p1", 0));
        verify(repo, never()).save(any());
    }

    @Test
    void transicionesDeEstadoInvalidasSeRechazan() {
        PlanTratamiento plan = planAceptado();
        plan.setEstado(PlanTratamiento.FINALIZADO);
        when(repo.findById("p1")).thenReturn(Optional.of(plan));

        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado("p1", "BORRADOR"));
    }

    @Test
    void cancelarConservaLoRealizadoYCancelaLoPendiente() {
        PlanTratamiento plan = planAceptado();
        plan.getPrestaciones().get(0).setEstado(Prestacion.REALIZADA);
        when(repo.findById("p1")).thenReturn(Optional.of(plan));
        when(repo.save(any(PlanTratamiento.class))).thenAnswer(inv -> inv.getArgument(0));

        service.cambiarEstado("p1", "cancelado");

        assertEquals(PlanTratamiento.CANCELADO, plan.getEstado());
        assertEquals(Prestacion.REALIZADA, plan.getPrestaciones().get(0).getEstado());
        assertEquals(Prestacion.CANCELADA, plan.getPrestaciones().get(1).getEstado());
    }
}
