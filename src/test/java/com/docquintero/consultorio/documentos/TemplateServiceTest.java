package com.docquintero.consultorio.documentos;

import com.docquintero.consultorio.documentos.service.TemplateService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TemplateServiceTest {

    private final TemplateService service = new TemplateService();

    @Test
    void laRecetaEscapaElTextoDelUsuario() {
        String html = service.generarReceta("<script>alert(1)</script>", "Quintero",
                "Amoxicilina 500 mg", "Cada 8 horas <b>por 7 días</b>");

        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;"));
        assertFalse(html.contains("<b>por"));
        assertTrue(html.contains("Amoxicilina 500 mg"));
    }

    @Test
    void elConsentimientoYElPresupuestoTambienEscapan() {
        assertFalse(service.generarConsentimiento("<img src=x onerror=alert(1)>", "Exodoncia").contains("<img"));
        assertFalse(service.generarPresupuesto("Ana", "<iframe>", 100000, "Limpieza").contains("<iframe>"));
    }
}
