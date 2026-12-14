package com.example.demo.controller;

import com.example.demo.dto.ResultadoImportacionCsvDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorCandidatos;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/candidatos")
@CrossOrigin(origins = "*")
public class CandidatoController {

    private final GestorCandidatos gestorCandidatos;

    public CandidatoController(GestorCandidatos gestorCandidatos) {
        this.gestorCandidatos = gestorCandidatos;
    }

    @PostMapping(value = "/importar-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResultadoImportacionCsvDTO> importarCsv(
        @RequestParam("archivo") MultipartFile archivo
    ) {
        return ResponseEntity.ok(gestorCandidatos.importarCsv(archivo));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> manejarReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "mensaje", ex.getMessage(),
                "errores", ex.getErrores()
        ));
    }
}