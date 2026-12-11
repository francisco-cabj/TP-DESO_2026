package com.example.demo.controller;

import com.example.demo.dto.AltaFactorRequestDTO;
import com.example.demo.dto.FactorDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import com.example.demo.service.GestorFactores;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/factores")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class FactorController {

    private final GestorFactores gestorFactores;
    private final EntityManager entityManager;

    /**
     * CU 017 - Dar de alta Factor
     */
    @PostMapping
    public ResponseEntity<?> crearFactor(@RequestBody AltaFactorRequestDTO request) {
        try {
            Competencia competencia = (request.getIdCompetencia() != null)
                    ? entityManager.find(Competencia.class, request.getIdCompetencia())
                    : null;

            if (request.getIdCompetencia() != null && (competencia == null || Boolean.FALSE.equals(competencia.getActivo()))) {
                return ResponseEntity.badRequest().body(Map.of("errores", List.of("La competencia seleccionada no existe.")));
            }

            Factor creado = gestorFactores.darDeAltaFactor(
                    request.getCodigo(),
                    request.getNombre(),
                    request.getDescripcion(),
                    competencia,
                    request.getNroOrden()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "mensaje", "El factor " + creado.getNombre() + " se ha creado correctamente",
                    "factor", toDTO(creado)
            ));
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    /**
     * CU 016 - Gestión de Factores
     */
    @GetMapping
    public ResponseEntity<List<FactorDTO>> buscarFactores(
            @RequestParam(required = false) String nombreCompetencia,
            @RequestParam(required = false) String nombreFactor) {

        List<FactorDTO> resultado = gestorFactores.buscarFactor(nombreCompetencia, nombreFactor)
                .stream()
                .map(this::toDTO)
                .toList();

        return ResponseEntity.ok(resultado);
    }

    private FactorDTO toDTO(Factor f) {
        return FactorDTO.builder()
                .id(f.getId())
                .nombre(f.getNombre())
                .descripcion(f.getDescripcion())
                .nroOrden(f.getNroOrden())
                .idCompetencia(f.getCompetencia() != null ? f.getCompetencia().getId() : null)
                .nombreCompetencia(f.getCompetencia() != null ? f.getCompetencia().getNombre() : null)
                .build();
    }
}