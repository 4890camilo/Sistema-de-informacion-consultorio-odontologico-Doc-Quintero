package com.docquintero.consultorio.documentos;

import com.docquintero.consultorio.auth.model.Rol;
import com.docquintero.consultorio.auth.model.Usuario;
import com.docquintero.consultorio.auth.repo.UsuarioRepository;
import com.docquintero.consultorio.documentos.model.Documento;
import com.docquintero.consultorio.documentos.repo.DocumentoRepository;
import com.docquintero.consultorio.pacientes.model.Paciente;
import com.docquintero.consultorio.pacientes.repo.PacienteRepository;
import com.docquintero.consultorio.security.JwtUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentosHttpIntegrationTest {

    private static final String ODONTOLOGO = "doc-test-odontologo@docquintero.test";
    private static final String PACIENTE = "doc-test-paciente";

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private DocumentoRepository documentoRepository;
    @Autowired private GridFsTemplate gridFs;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private ObjectMapper json;

    @BeforeEach
    void setUp() {
        limpiar();
        usuarioRepository.save(Usuario.builder().email(ODONTOLOGO).nombre("Odontologa").password("x")
                .roles(Set.of(Rol.ODONTOLOGO)).active(true).createdAt(LocalDateTime.now()).build());
        pacienteRepository.save(Paciente.builder().id(PACIENTE).firstName("Paciente").lastName("Prueba")
                .identificationNumber("DOC-TEST").build());
    }

    @AfterEach
    void limpiar() {
        usuarioRepository.findByEmail(ODONTOLOGO).ifPresent(usuarioRepository::delete);
        documentoRepository.findAll().stream().filter(d -> PACIENTE.equals(d.getPacienteId())).forEach(d -> {
            if (d.getGridFsId() != null) {
                gridFs.delete(Query.query(Criteria.where("_id").is(new ObjectId(d.getGridFsId()))));
            }
            documentoRepository.delete(d);
        });
        pacienteRepository.deleteById(PACIENTE);
    }

    private String token() {
        return "Bearer " + jwtUtils.generateTokenFromEmail(ODONTOLOGO);
    }

    @Test
    @DisplayName("Subir, descargar y anular: el contenido se guarda cifrado y se recupera integro")
    void cicloCompleto() throws Exception {
        byte[] original = "%PDF-1.4 consentimiento informado de prueba".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "../../consentimiento.pdf", "application/pdf", original);

        String body = mvc.perform(multipart("/api/documentos").file(file)
                        .param("pacienteId", PACIENTE).param("tipo", "CONSENTIMIENTO")
                        .header("Authorization", token()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("consentimiento.pdf"))
                .andExpect(jsonPath("$.subidoPor").value(ODONTOLOGO))
                .andReturn().getResponse().getContentAsString();
        String id = json.readTree(body).get("id").asText();

        Documento doc = documentoRepository.findById(id).orElseThrow();
        GridFSFile guardado = gridFs.findOne(Query.query(Criteria.where("_id").is(new ObjectId(doc.getGridFsId()))));
        byte[] almacenado = gridFs.getResource(guardado).getInputStream().readAllBytes();
        assertFalse(new String(almacenado, StandardCharsets.ISO_8859_1).contains("consentimiento"));
        assertFalse(Arrays.equals(original, almacenado));

        byte[] descargado = mvc.perform(get("/api/documentos/" + id + "/download").header("Authorization", token()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andReturn().getResponse().getContentAsByteArray();
        assertArrayEquals(original, descargado);

        mvc.perform(patch("/api/documentos/" + id + "/anular").header("Authorization", token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"Archivo equivocado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADO"));
        JsonNode lista = json.readTree(mvc.perform(get("/api/documentos/paciente/" + PACIENTE).header("Authorization", token()))
                .andReturn().getResponse().getContentAsString());
        assertEquals(0, lista.size());
        assertTrue(documentoRepository.findById(id).isPresent());
    }

    @Test
    @DisplayName("Rechaza tipos de archivo no permitidos")
    void rechazaTipoNoPermitido() throws Exception {
        MockMultipartFile exe = new MockMultipartFile("file", "virus.exe", "application/x-msdownload", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/documentos").file(exe)
                        .param("pacienteId", PACIENTE).param("tipo", "OTRO")
                        .header("Authorization", token()))
                .andExpect(status().isBadRequest());
    }
}
