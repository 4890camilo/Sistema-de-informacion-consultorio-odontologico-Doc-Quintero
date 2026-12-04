package com.docquintero.consultorio.config;

import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.security.JwtUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

@SpringBootTest
@AutoConfigureMockMvc
class ControlAccesoPorRolHttpTest {

    private static final Map<Rol, String> CUENTAS = Map.of(
            Rol.ADMINISTRADOR, "rol-test-admin@docquintero.test",
            Rol.ODONTOLOGO, "rol-test-odontologo@docquintero.test",
            Rol.AUXILIAR, "rol-test-auxiliar@docquintero.test");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        limpiar();
        CUENTAS.forEach((rol, email) -> usuarioRepository.save(Usuario.builder()
                .email(email).nombre(email).password("no-se-usa").roles(Set.of(rol)).active(true)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build()));
    }

    @AfterEach
    void limpiar() {
        CUENTAS.values().forEach(email -> usuarioRepository.findByEmail(email).ifPresent(usuarioRepository::delete));
    }

    private int estado(Rol rol, HttpMethod metodo, String url) throws Exception {
        MockHttpServletRequestBuilder req = request(metodo, url)
                .header("Authorization", "Bearer " + jwtUtils.generateTokenFromEmail(CUENTAS.get(rol)));
        if (metodo == HttpMethod.POST || metodo == HttpMethod.PUT || metodo == HttpMethod.PATCH) {
            req.contentType(MediaType.APPLICATION_JSON).content("{}");
        }
        return mvc.perform(req).andReturn().getResponse().getStatus();
    }

    private void permitido(Rol rol, HttpMethod metodo, String url) throws Exception {
        int s = estado(rol, metodo, url);
        assertTrue(s != 401 && s != 403, rol + " debería poder " + metodo + " " + url + " (respondió " + s + ")");
    }

    private void denegado(Rol rol, HttpMethod metodo, String url) throws Exception {
        assertEquals(403, estado(rol, metodo, url), rol + " NO debería poder " + metodo + " " + url);
    }

    @Test
    @DisplayName("Auxiliar: agenda y pacientes sí; información clínica, reportes y usuarios no")
    void auxiliar() throws Exception {
        Rol r = Rol.AUXILIAR;
        permitido(r, HttpMethod.GET, "/api/pacientes");
        permitido(r, HttpMethod.POST, "/api/pacientes");
        permitido(r, HttpMethod.GET, "/api/citas");
        permitido(r, HttpMethod.POST, "/api/citas");
        permitido(r, HttpMethod.PUT, "/api/citas/x/reschedule");
        permitido(r, HttpMethod.DELETE, "/api/citas/x");

        denegado(r, HttpMethod.GET, "/api/historia-clinica/paciente/x");
        denegado(r, HttpMethod.GET, "/api/historia-clinica/x/evoluciones");
        denegado(r, HttpMethod.GET, "/api/historia-clinica/x/odontograma");
        denegado(r, HttpMethod.GET, "/api/planes-tratamiento/paciente/x");
        denegado(r, HttpMethod.GET, "/api/documentos/paciente/x");
        denegado(r, HttpMethod.GET, "/api/reportes/resumen");
        denegado(r, HttpMethod.GET, "/api/usuarios");
        denegado(r, HttpMethod.POST, "/api/auth/register");
        denegado(r, HttpMethod.DELETE, "/api/pacientes/x");
    }

    @Test
    @DisplayName("Odontólogo: información clínica, reportes (HU-012) y consulta de agenda sí; agendar y usuarios no")
    void odontologo() throws Exception {
        Rol r = Rol.ODONTOLOGO;
        permitido(r, HttpMethod.GET, "/api/historia-clinica/paciente/x");
        permitido(r, HttpMethod.POST, "/api/historia-clinica/x/evoluciones");
        permitido(r, HttpMethod.GET, "/api/historia-clinica/x/periodontograma");
        permitido(r, HttpMethod.GET, "/api/planes-tratamiento/paciente/x");
        permitido(r, HttpMethod.GET, "/api/pacientes");
        permitido(r, HttpMethod.GET, "/api/citas");
        permitido(r, HttpMethod.PATCH, "/api/citas/x/estado");

        denegado(r, HttpMethod.POST, "/api/citas");
        denegado(r, HttpMethod.PUT, "/api/citas/x/reschedule");
        denegado(r, HttpMethod.DELETE, "/api/citas/x");
        permitido(r, HttpMethod.GET, "/api/reportes/resumen");
        denegado(r, HttpMethod.GET, "/api/usuarios");
        denegado(r, HttpMethod.DELETE, "/api/pacientes/x");
    }

    @Test
    @DisplayName("Administrador: acceso a todo")
    void administrador() throws Exception {
        Rol r = Rol.ADMINISTRADOR;
        permitido(r, HttpMethod.GET, "/api/usuarios");
        permitido(r, HttpMethod.GET, "/api/reportes/resumen");
        permitido(r, HttpMethod.GET, "/api/historia-clinica/paciente/x");
        permitido(r, HttpMethod.POST, "/api/citas");
        permitido(r, HttpMethod.DELETE, "/api/pacientes/x");
    }
}
