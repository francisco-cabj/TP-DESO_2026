package com.example.demo.controller;

import com.example.demo.dto.AltaPreguntaRequestDTO;
import com.example.demo.dto.ConsultorAutenticadoDTO;
import com.example.demo.dto.FactorDTO;
import com.example.demo.dto.ModificarPreguntaRequestDTO;
import com.example.demo.dto.OpcionRespuestaDTO;
import com.example.demo.dto.PreguntaDTO;
import com.example.demo.dto.PreguntaResumenDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.Factor;
import com.example.demo.model.OpcionRespuesta;
import com.example.demo.model.Pregunta;
import com.example.demo.model.TipoPregunta;
import com.example.demo.service.GestorPreguntas;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/preguntas")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class PreguntaController {

    private final GestorPreguntas gestorPreguntas;

    /** CU 020. Busca preguntas para la grilla de gestión. */
    @GetMapping
    public ResponseEntity<List<PreguntaResumenDTO>> buscarPregunta(
            @RequestParam(name = "competencia", required = false) String competencia,
            @RequestParam(name = "factor", required = false) String factor,
            @RequestParam(name = "nombrePregunta", required = false) String nombrePregunta) {

        List<PreguntaResumenDTO> preguntas = gestorPreguntas.buscarPreguntaPorTexto(
                competencia, factor, nombrePregunta
        );
        return ResponseEntity.ok(preguntas);
    }

    /** CU 022. Recupera la pregunta seleccionada para completar el formulario. */
    @GetMapping("/{id}")
    public ResponseEntity<PreguntaDTO> obtenerPreguntaPorId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(gestorPreguntas.obtenerPreguntaPorId(id));
    }

    /** CU 022. Guarda los cambios de la pregunta identificada por la URL. */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> modificarPregunta(
            @PathVariable("id") Long id, @RequestBody ModificarPreguntaRequestDTO datos) {
        PreguntaDTO modificada = gestorPreguntas.modificarPregunta(id, datos);
        return ResponseEntity.ok(Map.of(
                "mensaje", "La operación ha culminado con éxito",
                "pregunta", modificada
        ));
    }

    /** CU 023. La baja se atribuye al consultor autenticado en la sesión del servidor. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarPregunta(
            @PathVariable("id") Long id,
            @SessionAttribute(name = LoginController.CONSULTOR_AUTENTICADO, required = false)
            ConsultorAutenticadoDTO consultor) {
        if (consultor == null || consultor.getUsuario() == null || consultor.getUsuario().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "errores", List.of("Debe iniciar sesión para eliminar una pregunta.")
            ));
        }

        String nombre = gestorPreguntas.darDeBajaPregunta(id, consultor.getUsuario());
        return ResponseEntity.ok(Map.of(
                "mensaje", "Los datos de la pregunta " + nombre + " han sido eliminados del sistema."
        ));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, List<String>>> manejarError(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
    }

    /**
     * CU 021 - Dar de alta Pregunta
     */
    @PostMapping
    public ResponseEntity<?> crearPregunta(@RequestBody AltaPreguntaRequestDTO request) {
        Competencia competencia = request.getIdCompetencia() == null ? null
                : Competencia.builder().id(request.getIdCompetencia()).build();
        Factor factor = request.getIdFactor() == null ? null
                : Factor.builder().id(request.getIdFactor()).build();
        ConjuntoOpciones conjunto = request.getIdConjuntoOpciones() == null ? null
                : ConjuntoOpciones.builder().id(request.getIdConjuntoOpciones()).build();
        List<OpcionRespuesta> opciones = request.getPonderaciones() == null ? null
                : request.getPonderaciones().stream()
                        .map(p -> p == null ? null
                                : OpcionRespuesta.builder().orden(p.getOrden()).puntaje(p.getPuntaje()).build())
                        .toList();

        Pregunta creada = gestorPreguntas.darDeAltaPregunta(
                competencia, factor, request.getNombre(), request.getEnunciado(),
                request.getDescripcion(), opciones, parsearTipo(request.getTipo()), conjunto);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "La Pregunta " + creada.getNombre() + " se ha creado correctamente",
                "pregunta", toDTO(creada)
        ));
    }

    /**
     * CU 021 - Factores de la competencia elegida
     */
    @GetMapping("/factores")
    public ResponseEntity<List<FactorDTO>> obtenerFactoresPorCompetencia(@RequestParam(required = false) Long idCompetencia) {
        List<FactorDTO> factores = gestorPreguntas.obtenerFactoresPorCompetencia(idCompetencia).stream()
                .map(f -> FactorDTO.builder()
                        .id(f.getId())
                        .nombre(f.getNombre())
                        .descripcion(f.getDescripcion())
                        .nroOrden(f.getNroOrden())
                        .idCompetencia(f.getCompetencia().getId())
                        .nombreCompetencia(f.getCompetencia().getNombre())
                        .build())
                .toList();
        return ResponseEntity.ok(factores);
    }

    private TipoPregunta parsearTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return null;
        }
        try {
            return TipoPregunta.valueOf(tipo.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            String validos = Arrays.stream(TipoPregunta.values()).map(Enum::name).collect(Collectors.joining(", "));
            throw new ReglaNegocioException("El tipo de pregunta '" + tipo.trim() + "' no es válido. Valores permitidos: " + validos + ".");
        }
    }

    private PreguntaDTO toDTO(Pregunta p) {
        Factor f = p.getFactor();
        Competencia c = f.getCompetencia();
        ConjuntoOpciones co = p.getConjuntoOpciones();
        List<OpcionRespuestaDTO> opciones = p.getOpciones().stream()
                .map(o -> OpcionRespuestaDTO.builder()
                        .id(o.getId()).texto(o.getTexto()).puntaje(o.getPuntaje()).orden(o.getOrden()).build())
                .toList();
        return PreguntaDTO.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .enunciado(p.getEnunciado())
                .descripcion(p.getDescripcion())
                .tipo(p.getTipo().name())
                .idCompetencia(c.getId())
                .nombreCompetencia(c.getNombre())
                .idFactor(f.getId())
                .nombreFactor(f.getNombre())
                .idConjuntoOpciones(co.getId())
                .nombreConjuntoOpciones(co.getNombre())
                .opciones(opciones)
                .build();
    }
}
