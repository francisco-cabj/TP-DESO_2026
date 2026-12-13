package com.example.demo.controller;

import com.example.demo.dto.AltaCompetenciaRequestDTO;
import com.example.demo.dto.CompetenciaDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.service.GestorCompetencias;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class CompetenciaController {

    private final GestorCompetencias gestorCompetencias;

    @GetMapping
    public ResponseEntity<List<CompetenciaDTO>> buscar(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorCompetencias.buscarCompetencias(nombre));
    }

    @PostMapping
    public ResponseEntity<CompetenciaDTO> darDeAlta(@RequestBody AltaCompetenciaRequestDTO request) {
        CompetenciaDTO creada = gestorCompetencias.darDeAltaCompetencia(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity< Map < String, Object >> manejarReglaNegocio(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", ex.getMessage(),
                "errores", ex.getErrores()
        ));
    }
}
