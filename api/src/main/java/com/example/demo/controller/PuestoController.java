package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Empresa;
import com.example.demo.model.Puesto;
import com.example.demo.service.GestorPuestos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/puestos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class PuestoController {

    private final GestorPuestos gestorPuestos;

    /**
     * CU 008 - Buscar puestos por filtros
     */
    @GetMapping
    public ResponseEntity<List<PuestoDTO>> buscarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String empresa) {

        List<PuestoDTO> resultado = gestorPuestos.buscarPuestos(codigo, nombre, empresa)
                .stream()
                .map(this::toDTO)
                .toList();

        return ResponseEntity.ok(resultado);
    }

    /**
     * CU 009 - Dar de alta un puesto
     */
    @PostMapping
    public ResponseEntity<?> crearPuesto(@RequestBody AltaPuestoRequestDTO request) {
        try {
            Puesto creado = gestorPuestos.darDeAltaPuesto(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "mensaje", "El puesto " + creado.getNombre() + " se ha creado correctamente",
                    "puesto", toDTO(creado)
            ));
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    @GetMapping("/empresas")
    public ResponseEntity<List<EmpresaDTO>> listarEmpresas() {
        List<EmpresaDTO> empresas = gestorPuestos.listarEmpresas()
                .stream()
                .map(this::toEmpresaDTO)
                .toList();
        return ResponseEntity.ok(empresas);
    }

    @GetMapping("/competencias")
    public ResponseEntity<List<CompetenciaDTO>> listarCompetencias() {
        List<CompetenciaDTO> competencias = gestorPuestos.listarCompetenciasActivas()
                .stream()
                .map(this::toCompetenciaDTO)
                .toList();
        return ResponseEntity.ok(competencias);
    }

    private PuestoDTO toDTO(Puesto p) {
        List<CompetenciaRequeridaDTO> compDTOs = (p.getCompetenciasRequeridas() == null)
                ? List.of()
                : p.getCompetenciasRequeridas().stream()
                        .map(cr -> CompetenciaRequeridaDTO.builder()
                                .idCompetencia(cr.getCompetencia().getId())
                                .nombreCompetencia(cr.getCompetencia().getNombre())
                                .puntajeMinimo(cr.getPuntajeMinimo())
                                .build())
                        .toList();

        return PuestoDTO.builder()
                .codigo(p.getCodigo())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .idEmpresa(p.getEmpresa() != null ? p.getEmpresa().getId() : null)
                .nombreEmpresa(p.getEmpresa() != null ? p.getEmpresa().getNombre() : null)
                .competenciasRequeridas(compDTOs)
                .build();
    }

    private EmpresaDTO toEmpresaDTO(Empresa e) {
        return EmpresaDTO.builder()
                .id(e.getId())
                .nombre(e.getNombre())
                .build();
    }

    private CompetenciaDTO toCompetenciaDTO(Competencia c) {
        return CompetenciaDTO.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .tipo(c.getTipo())
                .build();
    }
}