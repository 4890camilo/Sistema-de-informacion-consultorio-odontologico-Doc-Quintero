package com.docquintero.consultorio.reportes.controller;

import com.docquintero.consultorio.reportes.model.ReporteSummary;
import com.docquintero.consultorio.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Indicadores de citas e ingresos por procedimientos realizados")
public class ReporteController {

    @Autowired
    private ReporteService service;

    @GetMapping("/resumen")
    @Operation(summary = "Resumen de indicadores",
            description = "Citas e ingresos del rango [desde, hasta] (yyyy-MM-dd). Por defecto, el mes en curso.")
    public ResponseEntity<ReporteSummary> obtenerResumen(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(service.obtenerResumen(desde, hasta));
    }
}
