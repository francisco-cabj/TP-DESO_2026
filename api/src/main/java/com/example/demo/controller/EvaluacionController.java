package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorEvaluaciones;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class EvaluacionController {

    private final GestorEvaluaciones gestorEvaluaciones;

    @GetMapping("/candidatos")
    public ResponseEntity<List<CandidatoEvaluacionDTO>> buscarCandidatos(
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Long nroCandidato) {
        return ResponseEntity.ok(gestorEvaluaciones.buscarCandidatos(apellido, nombre, nroCandidato));
    }

    @PostMapping("/validar-candidatos")
    public ResponseEntity<ValidacionCandidatosDTO> validarCandidatos(@RequestBody List<Long> nrosCandidatos) {
        return ResponseEntity.ok(gestorEvaluaciones.validarCandidatos(nrosCandidatos));
    }

    @GetMapping("/validar-puesto/{codigoPuesto}")
    public ResponseEntity<ValidacionPuestoDTO> validarPuesto(@PathVariable String codigoPuesto) {
        return ResponseEntity.ok(gestorEvaluaciones.validarPuestoParaEvaluacion(codigoPuesto));
    }

    @PostMapping("/generar-claves")
    public ResponseEntity<List<CandidatoClaveDTO>> generarClaves(@RequestBody List<Long> nrosCandidatos) {
        return ResponseEntity.ok(gestorEvaluaciones.generarClavesAcceso(nrosCandidatos));
    }

    @PostMapping
    public ResponseEntity<EvaluacionCreadaDTO> evaluarCandidatos(@RequestBody EvaluarCandidatosRequestDTO request) {
        EvaluacionCreadaDTO creada = gestorEvaluaciones.evaluarCandidatos(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/{idEvaluacion}/exportar")
    public ResponseEntity<byte[]> exportarNomina(
            @PathVariable Long idEvaluacion,
            @RequestParam(defaultValue = "EXCEL") String formato) {
        GestorEvaluaciones.ArchivoExportado archivo = gestorEvaluaciones.exportNominaEvaluacion(idEvaluacion, formato);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo.nombreArchivo() + "\"")
                .contentType(MediaType.parseMediaType(archivo.contentType()))
                .body(archivo.contenido());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<?> manejarReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", ex.getMessage(),
                "errores", ex.getErrores()
        ));
    }
}
