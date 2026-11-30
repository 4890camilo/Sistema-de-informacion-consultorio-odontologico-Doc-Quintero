package com.docquintero.consultorio.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AntiInyeccionNoSqlHttpTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Rechaza operadores $ en el cuerpo JSON, en nombres de parámetros y en valores JSON")
    void rechazaOperadores() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":{\"$ne\":null},\"password\":{\"$ne\":null}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La solicitud contiene operadores de consulta no permitidos."));
        mvc.perform(get("/api/pacientes").param("q[$regex]", ".*")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/pacientes").param("q", "{\"$gt\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deja pasar solicitudes normales, incluso con el carácter $ dentro de un texto")
    void dejaPasarSolicitudesNormales() throws Exception {
        int estado = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nadie@test.com\",\"password\":\"clave $ 120.000\"}"))
                .andReturn().getResponse().getStatus();
        assertEquals(401, estado, "llega al login y falla solo por credenciales");
    }

    @Test
    void detectaOperadoresAnidados() {
        assertTrue(AntiInyeccionNoSqlFilter.valorConOperador("{\"a\":[{\"b\":{\"$where\":\"1\"}}]}"));
        assertFalse(AntiInyeccionNoSqlFilter.valorConOperador("Pérez $"));
        assertTrue(AntiInyeccionNoSqlFilter.claveSospechosa("$where"));
        assertFalse(AntiInyeccionNoSqlFilter.claveSospechosa("odontologoId"));
    }
}
