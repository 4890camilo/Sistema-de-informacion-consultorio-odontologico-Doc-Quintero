package com.docquintero.consultorio.auth.service;

import com.docquintero.consultorio.auth.dto.UsuarioResponse;
import com.docquintero.consultorio.auth.dto.UsuarioUpdateRequest;
import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.security.UserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    private Usuario admin;
    private Usuario odontologo;

    @BeforeEach
    void setUp() {
        admin = Usuario.builder().id("u-admin").email("admin@docquintero.com").nombre("Admin")
                .password("hash-admin").roles(Set.of(Rol.ADMINISTRADOR)).active(true).build();
        odontologo = Usuario.builder().id("u-odo").email("odo@docquintero.com").nombre("Odontóloga")
                .password("hash-odo").roles(Set.of(Rol.ODONTOLOGO)).active(true).build();

        UserPrincipal principal = UserPrincipal.create(admin);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void cadaCuentaTieneUnSoloRolDeLosTresPermitidos() {

        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        assertThrows(IllegalArgumentException.class, () -> service.actualizar("u-odo", new UsuarioUpdateRequest(
                "odo@docquintero.com", "Odontóloga", Set.of(Rol.ODONTOLOGO, Rol.AUXILIAR), null)));
        assertThrows(IllegalArgumentException.class, () -> service.actualizar("u-odo", new UsuarioUpdateRequest(
                "odo@docquintero.com", "Odontóloga", Set.of(), null)));
        verify(repo, never()).save(any());
    }

    @Test
    void editarCambiaDatosYConservaLaContrasenaSiNoSeEnvia() {
        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        when(repo.findByEmail("nuevo@docquintero.com")).thenReturn(Optional.empty());
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse r = service.actualizar("u-odo", new UsuarioUpdateRequest(
                "nuevo@docquintero.com", "Dra. Nueva", Set.of(Rol.AUXILIAR), null));

        assertEquals("nuevo@docquintero.com", r.getEmail());
        assertEquals("Dra. Nueva", r.getNombre());
        assertEquals(Set.of(Rol.AUXILIAR), r.getRoles());
        assertEquals("hash-odo", odontologo.getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void editarConContrasenaLaGuardaCifrada() {
        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        when(passwordEncoder.encode("NuevaClave1")).thenReturn("hash-nuevo");
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizar("u-odo", new UsuarioUpdateRequest(
                "odo@docquintero.com", "Odontóloga", Set.of(Rol.ODONTOLOGO), "NuevaClave1"));

        assertEquals("hash-nuevo", odontologo.getPassword());
    }

    @Test
    void editarRechazaCorreoDeOtraCuenta() {
        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        when(repo.findByEmail("admin@docquintero.com")).thenReturn(Optional.of(admin));

        assertThrows(IllegalArgumentException.class, () -> service.actualizar("u-odo", new UsuarioUpdateRequest(
                "admin@docquintero.com", "Odontóloga", Set.of(Rol.ODONTOLOGO), null)));
        verify(repo, never()).save(any());
    }

    @Test
    void desactivarCuentaNoLaBorra() {
        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse r = service.cambiarEstado("u-odo", false);

        assertFalse(r.isActive());
        verify(repo, never()).delete(any());
        verify(repo, never()).deleteById(any());
    }

    @Test
    void reactivarCuenta() {
        odontologo.setActive(false);
        when(repo.findById("u-odo")).thenReturn(Optional.of(odontologo));
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertTrue(service.cambiarEstado("u-odo", true).isActive());
    }

    @Test
    void noPuedeDesactivarSuPropiaCuenta() {
        when(repo.findById("u-admin")).thenReturn(Optional.of(admin));

        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado("u-admin", false));
        verify(repo, never()).save(any());
    }

    @Test
    void noPuedeDesactivarAlUltimoAdministrador() {
        Usuario otroAdmin = Usuario.builder().id("u-admin2").email("admin2@docquintero.com")
                .roles(Set.of(Rol.ADMINISTRADOR)).active(true).build();
        when(repo.findById("u-admin2")).thenReturn(Optional.of(otroAdmin));
        when(repo.countByRolesInAndActiveTrue(anyCollection())).thenReturn(1L);

        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado("u-admin2", false));
        verify(repo, never()).save(any());
    }

    @Test
    void noPuedeQuitarseASiMismoElRolDeAdministrador() {
        when(repo.findById("u-admin")).thenReturn(Optional.of(admin));

        assertThrows(IllegalArgumentException.class, () -> service.actualizar("u-admin", new UsuarioUpdateRequest(
                "admin@docquintero.com", "Admin", Set.of(Rol.ODONTOLOGO), null)));
        verify(repo, never()).save(any());
    }

    @Test
    void cuentaInexistenteDevuelve404() {
        when(repo.findById("nadie")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.obtener("nadie"));
    }
}
