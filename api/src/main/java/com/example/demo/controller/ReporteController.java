package com.example.demo.controller;

import com.example.demo.dto.EvaluacionDTO;
import com.example.demo.dto.OrdenMeritoDTO;
import com.example.demo.dto.PuestoResumenMeritoDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorReportes;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes/orden-merito")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ReporteController {

    private final GestorReportes gestorReportes;

    @GetMapping("/puestos")
    public ResponseEntity<List<PuestoResumenMeritoDTO>> listarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(gestorReportes.listarPuestosParaMerito(codigo, nombre, empresa));
    }

    @GetMapping("/puestos/{codigoPuesto}/evaluaciones")
    public ResponseEntity<?> listarEvaluaciones(@PathVariable String codigoPuesto) {
        try {
            List<EvaluacionDTO> evaluaciones = gestorReportes.listarEvaluacionesPorPuesto(codigoPuesto);
            return ResponseEntity.ok(evaluaciones);
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    /**
     * CU 028 - Emitir Orden de Mérito (Formato JSON vía Bridge)
     */
    @GetMapping("/{codigoPuesto}")
    public ResponseEntity<?> emitirOrdenMerito(
            @PathVariable String codigoPuesto,
            @RequestParam(required = false) Long idEvaluacion) {
        try {
            OrdenMeritoDTO reporte = gestorReportes.emitirOrdenMeritoJson(codigoPuesto, idEvaluacion);
            return ResponseEntity.ok(reporte);
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    /**
     * CU 028 - Emitir Orden de Mérito (Formato Impresión vía Bridge)
     */
    @GetMapping(value = "/{codigoPuesto}/impresion", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<?> emitirOrdenMeritoImpresion(
            @PathVariable String codigoPuesto,
            @RequestParam(required = false) Long idEvaluacion) {
        try {
            String texto = gestorReportes.emitirOrdenMeritoImpresion(codigoPuesto, idEvaluacion);
            return ResponseEntity.ok()
                    .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                    .body(texto);
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    /**
     * CU 028 - Emitir Orden de Mérito (Formato CSV vía Bridge)
     */
    @GetMapping(value = "/{codigoPuesto}/csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<?> emitirOrdenMeritoCsv(
            @PathVariable String codigoPuesto,
            @RequestParam(required = false) Long idEvaluacion) {
        try {
            String csv = gestorReportes.emitirOrdenMeritoCsv(codigoPuesto, idEvaluacion);
            String filename = "orden_merito_" + codigoPuesto.trim().toUpperCase() + ".csv";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                    .body(csv);
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }
}