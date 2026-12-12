package com.example.demo.controller;

import com.example.demo.dto.AltaOpcionRespuestaRequestDTO;
import com.example.demo.dto.ConjuntoOpcionesDTO;
import com.example.demo.dto.ItemConjuntoDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.ItemConjunto;
import com.example.demo.service.GestorOpcionesRespuesta;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/opciones-respuesta")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class OpcionRespuestaController {

    private final GestorOpcionesRespuesta gestorOpcionesRespuesta;

    /**
     * CU 029 - Dar de alta opción de respuesta
     */
    @PostMapping
    public ResponseEntity<?> crearOpcion(@RequestBody AltaOpcionRespuestaRequestDTO request) {
        try {
            List<ItemConjunto> items = request.getOpciones() == null ? null
                    : request.getOpciones().stream()
                            .map(dto -> dto == null ? null
                                    : ItemConjunto.builder().orden(dto.getOrden()).descripcion(dto.getDescripcion()).build())
                            .toList();

            ConjuntoOpciones creado = gestorOpcionesRespuesta.darDeAltaOpcion(
                    request.getNombre(), request.getDescripcion(), items);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "mensaje", "La opción " + creado.getNombre() + " se ha creado correctamente",
                    "opcion", toDTO(creado)
            ));
        } catch (ReglaNegocioException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }

    /**
     * CU 024 - Búsqueda de opciones de respuesta
     */
    @GetMapping
    public ResponseEntity<List<ConjuntoOpcionesDTO>> buscarOpciones(@RequestParam(required = false) String nombre) {
        List<ConjuntoOpcionesDTO> resultado = gestorOpcionesRespuesta.buscarOpciones(nombre)
                .stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(resultado);
    }

    private ConjuntoOpcionesDTO toDTO(ConjuntoOpciones c) {
        List<ItemConjuntoDTO> items = c.getItems().stream()
                .filter(Objects::nonNull)
                .map(i -> ItemConjuntoDTO.builder().orden(i.getOrden()).descripcion(i.getDescripcion()).build())
                .toList();
        return ConjuntoOpcionesDTO.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .opciones(items)
                .build();
    }
}
