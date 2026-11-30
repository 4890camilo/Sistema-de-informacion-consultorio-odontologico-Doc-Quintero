package com.docquintero.consultorio.auth;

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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GestionCuentasHttpIntegrationTest {

    private static final String ADMIN = "http-test-admin@docquintero.test";
    private static final String ODONTOLOGO = "http-test-odontologo@docquintero.test";
    private static final String CLAVE = "ClaveDePrueba123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    private String odontologoId;

    @BeforeEach
    void setUp() {
        limpiar();
        crear(ADMIN, Rol.ADMINISTRADOR);
        odontologoId = crear(ODONTOLOGO, Rol.ODONTOLOGO).getId();
    }

    @AfterEach
    void limpiar() {
        List.of(ADMIN, ODONTOLOGO).forEach(email ->
                usuarioRepository.findByEmail(email).ifPresent(usuarioRepository::delete));
    }

    private Usuario crear(String email, Rol rol) {
        return usuarioRepository.save(Usuario.builder()
                .email(email).nombre(email).password(passwordEncoder.encode(CLAVE))
                .roles(Set.of(rol)).active(true)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build());
    }

    private String bearer(String email) {
        return "Bearer " + jwtUtils.generateTokenFromEmail(email);
    }

    @Test
    @DisplayName("Sin token, la API responde 401")
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Un odontólogo no puede listar ni editar cuentas (403)")
    void odontologoNoGestionaCuentas() throws Exception {
        mvc.perform(get("/api/usuarios").header("Authorization", bearer(ODONTOLOGO)))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/usuarios/" + odontologoId + "/desactivar").header("Authorization", bearer(ODONTOLOGO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("El administrador lista y edita cuentas")
    void administradorEditaCuenta() throws Exception {
        mvc.perform(get("/api/usuarios").header("Authorization", bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email == '" + ODONTOLOGO + "')]").exists())
                .andExpect(jsonPath("$[0].password").doesNotExist());

        mvc.perform(put("/api/usuarios/" + odontologoId)
                        .header("Authorization", bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + ODONTOLOGO + "\",\"nombre\":\"Dra. Editada\",\"roles\":[\"AUXILIAR\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Dra. Editada"))
                .andExpect(jsonPath("$.roles.length()").value(1))
                .andExpect(jsonPath("$.roles[0]").value("AUXILIAR"));
    }

    @Test
    @DisplayName("Una cuenta desactivada pierde el acceso de inmediato y no puede iniciar sesión")
    void cuentaDesactivadaPierdeAcceso() throws Exception {
        String tokenOdontologo = bearer(ODONTOLOGO);
        mvc.perform(get("/api/auth/me").header("Authorization", tokenOdontologo))
                .andExpect(status().isOk());

        mvc.perform(patch("/api/usuarios/" + odontologoId + "/desactivar").header("Authorization", bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mvc.perform(get("/api/auth/me").header("Authorization", tokenOdontologo))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + ODONTOLOGO + "\",\"password\":\"" + CLAVE + "\"}"))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Correo o contraseña incorrectos"));
    }

    @Test
    @DisplayName("Contraseña incorrecta responde 401, no 500")
    void credencialesInvalidasResponde401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + ADMIN + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("El administrador no puede desactivarse a sí mismo")
    void adminNoSeDesactivaASiMismo() throws Exception {
        String adminId = usuarioRepository.findByEmail(ADMIN).orElseThrow().getId();
        mvc.perform(patch("/api/usuarios/" + adminId + "/desactivar").header("Authorization", bearer(ADMIN)))
                .andExpect(status().isBadRequest());
    }
}
