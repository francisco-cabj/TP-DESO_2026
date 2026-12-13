package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.PreguntaDAO;
import com.example.demo.dto.PreguntaResumenDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.Factor;
import com.example.demo.model.ItemConjunto;
import com.example.demo.model.OpcionRespuesta;
import com.example.demo.model.Pregunta;
import com.example.demo.model.TipoPregunta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Gestión de preguntas, búsquedas del CU 020 y alta del CU 021.
 */
@Service
@RequiredArgsConstructor
public class GestorPreguntas {

    private static final int MAX_NOMBRE = 150;
    private static final int MAX_ENUNCIADO = 1000;
    private static final int MAX_DESCRIPCION = 500;
    private static final double PUNTAJE_TOTAL = 10.0;
    private static final double TOLERANCIA = 0.0001;

    private final DAOFactory daoFactory;

    /**
     * Búsqueda de preguntas activas por competencia, factor y nombre (filtros opcionales).
     */
    @Transactional(readOnly = true)
    public List<Pregunta> buscarPregunta(Competencia competencia, Factor factor, String nombrePregunta) {
        String filtro = (nombrePregunta == null || nombrePregunta.isBlank()) ? null : nombrePregunta.trim();
        return daoFactory.crearPreguntaDAO().buscarPregunta(competencia, factor, filtro);
    }

    /**
     * CU 021 - Factores activos de una competencia, para cargar la pantalla al elegirla.
     * Sin id de competencia devuelve una lista vacía.
     */
    @Transactional(readOnly = true)
    public List<Factor> obtenerFactoresPorCompetencia(Long idCompetencia) {
        if (idCompetencia == null) {
            return List.of();
        }
        return daoFactory.crearFactorDAO().obtenerFactoresPorCompetencia(idCompetencia);
    }

    /**
     * CU 021 - Dar de alta Pregunta. Cada etapa de validación (flujos 2.A a 2.C) corta con
     * {@link ReglaNegocioException} antes de pasar a la siguiente. Competencia, factor y conjunto
     * pueden llegar solo con su id; se cargan las entidades reales. De cada opción recibida solo se
     * usan orden y puntaje: el texto se toma del ítem del conjunto con ese orden.
     */
    @Transactional
    public Pregunta darDeAltaPregunta(Competencia competencia, Factor factor, String nombre, String enunciado,
                                      String descripcion, List<OpcionRespuesta> opciones,
                                      TipoPregunta tipoPregunta, ConjuntoOpciones conjunto) {
        validarOmisiones(competencia, factor, nombre, enunciado, conjunto, opciones);
        validarLongitudes(nombre, enunciado, descripcion);

        Competencia competenciaReal = daoFactory.crearCompetenciaDAO().buscarPorId(competencia.getId()).orElse(null);
        Factor factorReal = daoFactory.crearFactorDAO().obtenerPorId(factor.getId()).orElse(null);
        ConjuntoOpciones conjuntoReal = daoFactory.crearOpcionRespuestaDAO().obtenerPorId(conjunto.getId()).orElse(null);
        validarReferencias(competenciaReal, factorReal, conjuntoReal);

        validarPonderaciones(opciones, conjuntoReal);

        String nombreMayus = normalizar(nombre);
        String enunciadoMayus = normalizar(enunciado);
        validarPreguntaNoExistente(factorReal.getId(), nombreMayus, enunciadoMayus);

        Pregunta pregunta = Pregunta.builder()
                .nombre(nombreMayus)
                .enunciado(enunciadoMayus)
                .descripcion(descripcion == null || descripcion.isBlank() ? null : normalizar(descripcion))
                .tipo(tipoPregunta == null ? TipoPregunta.OPCION_MULTIPLE : tipoPregunta)
                .activo(true)
                .factor(factorReal)
                .conjuntoOpciones(conjuntoReal)
                .build();

        Map<Integer, String> textoPorOrden = conjuntoReal.getItems().stream()
                .collect(Collectors.toMap(ItemConjunto::getOrden, ItemConjunto::getDescripcion));
        opciones.stream()
                .sorted(Comparator.comparing(OpcionRespuesta::getOrden))
                .map(o -> OpcionRespuesta.builder()
                        .orden(o.getOrden())
                        .puntaje(o.getPuntaje())
                        .texto(textoPorOrden.get(o.getOrden()))
                        .activo(true)
                        .build())
                .forEach(pregunta::agregarOpcion);

        daoFactory.crearPreguntaDAO().crearPregunta(pregunta);
        return pregunta;
    }

    /** Flujo 2.A: junta todas las omisiones. */
    private void validarOmisiones(Competencia competencia, Factor factor, String nombre, String enunciado,
                                  ConjuntoOpciones conjunto, List<OpcionRespuesta> opciones) {
        List<String> omisiones = new ArrayList<>();
        if (competencia == null || competencia.getId() == null) {
            omisiones.add("El campo Competencia es obligatorio.");
        }
        if (factor == null || factor.getId() == null) {
            omisiones.add("El campo Factor es obligatorio.");
        }
        if (esVacio(nombre)) {
            omisiones.add("El campo Nombre de Pregunta es obligatorio.");
        }
        if (esVacio(enunciado)) {
            omisiones.add("El campo Pregunta es obligatorio.");
        }
        if (conjunto == null || conjunto.getId() == null) {
            omisiones.add("El campo Opción de Respuesta es obligatorio.");
        } else if (opciones == null || opciones.isEmpty()) {
            omisiones.add("Debe cargar las ponderaciones de las opciones de respuesta.");
        } else {
            IntStream.range(0, opciones.size()).forEach(i -> {
                OpcionRespuesta o = opciones.get(i);
                int pos = i + 1;
                if (o == null || o.getOrden() == null) {
                    omisiones.add("La ponderación " + pos + " no tiene orden de opción.");
                }
                if (o == null || o.getPuntaje() == null) {
                    omisiones.add("La ponderación " + pos + " no tiene puntaje.");
                }
            });
        }
        if (!omisiones.isEmpty()) {
            throw new ReglaNegocioException(omisiones);
        }
    }

    /** Flujo 2.B: longitudes máximas del esquema, medidas sobre el texto sin espacios de los extremos. */
    private void validarLongitudes(String nombre, String enunciado, String descripcion) {
        List<String> excesos = new ArrayList<>();
        if (nombre.trim().length() > MAX_NOMBRE) {
            excesos.add("El campo Nombre de Pregunta no puede superar los " + MAX_NOMBRE + " caracteres.");
        }
        if (enunciado.trim().length() > MAX_ENUNCIADO) {
            excesos.add("El campo Pregunta no puede superar los " + MAX_ENUNCIADO + " caracteres.");
        }
        if (descripcion != null && descripcion.trim().length() > MAX_DESCRIPCION) {
            excesos.add("El campo Descripción no puede superar los " + MAX_DESCRIPCION + " caracteres.");
        }
        if (!excesos.isEmpty()) {
            throw new ReglaNegocioException(excesos);
        }
    }

    /** Competencia, factor y conjunto deben existir y estar activos; el factor debe pertenecer a la competencia. */
    private void validarReferencias(Competencia competencia, Factor factor, ConjuntoOpciones conjunto) {
        List<String> errores = new ArrayList<>();
        if (competencia == null || !Boolean.TRUE.equals(competencia.getActivo())) {
            errores.add("La competencia seleccionada no existe.");
        }
        if (factor == null || !Boolean.TRUE.equals(factor.getActivo())) {
            errores.add("El factor seleccionado no existe.");
        }
        if (conjunto == null || !Boolean.TRUE.equals(conjunto.getActivo())) {
            errores.add("La opción de respuesta seleccionada no existe.");
        }
        if (errores.isEmpty() && !Objects.equals(factor.getCompetencia().getId(), competencia.getId())) {
            errores.add("El factor seleccionado no pertenece a la competencia seleccionada.");
        }
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }
    }

    /** Una ponderación por ítem del conjunto, cada puntaje válido y suma total igual a 10. */
    private void validarPonderaciones(List<OpcionRespuesta> opciones, ConjuntoOpciones conjunto) {
        List<String> errores = new ArrayList<>();
        Set<Integer> ordenesItems = conjunto.getItems().stream()
                .map(ItemConjunto::getOrden).collect(Collectors.toSet());

        List<Integer> ordenes = opciones.stream().map(OpcionRespuesta::getOrden).toList();
        Set<Integer> repetidos = ordenes.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() > 1)
                .map(Map.Entry::getKey).collect(Collectors.toCollection(TreeSet::new));
        List<Integer> sobrantes = ordenes.stream().filter(o -> !ordenesItems.contains(o)).distinct().sorted().toList();
        List<Integer> faltantes = ordenesItems.stream().filter(o -> !ordenes.contains(o)).sorted().toList();

        if (!repetidos.isEmpty()) {
            errores.add("Hay ponderaciones repetidas para las opciones: " + repetidos + ".");
        }
        if (!sobrantes.isEmpty()) {
            errores.add("Hay ponderaciones para opciones que no pertenecen al conjunto: " + sobrantes + ".");
        }
        if (!faltantes.isEmpty()) {
            errores.add("Faltan ponderaciones para las opciones: " + faltantes + ".");
        }
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        IntStream.range(0, opciones.size())
                .filter(i -> !puntajeValido(opciones.get(i).getPuntaje()))
                .forEach(i -> errores.add("El puntaje de la opción " + opciones.get(i).getOrden()
                        + " debe ser un número mayor o igual a 0."));
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        double suma = opciones.stream().mapToDouble(OpcionRespuesta::getPuntaje).sum();
        if (Math.abs(suma - PUNTAJE_TOTAL) > TOLERANCIA) {
            throw new ReglaNegocioException("Los puntajes deben sumar " + (int) PUNTAJE_TOTAL
                    + " y actualmente suman " + formatear(suma) + ".");
        }
    }

    /** Flujo 2.C: la pregunta ya existe en el factor (se informan las validaciones no superadas). */
    private void validarPreguntaNoExistente(Long idFactor, String nombre, String enunciado) {
        PreguntaDAO dao = daoFactory.crearPreguntaDAO();
        List<String> errores = new ArrayList<>();
        if (dao.existePorNombreEnFactor(idFactor, nombre)) {
            errores.add("El nombre de pregunta '" + nombre + "' ya existe para la competencia y el factor seleccionados.");
        }
        if (dao.existePorEnunciadoEnFactor(idFactor, enunciado)) {
            errores.add("El enunciado de la pregunta ya existe para la competencia y el factor seleccionados.");
        }
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }
    }

    /** Evita mostrar errores de redondeo binario (por ejemplo, 9.899999999999999). */
    private String formatear(double valor) {
        return BigDecimal.valueOf(valor).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private boolean puntajeValido(Double puntaje) {
        return Double.isFinite(puntaje) && puntaje >= 0;
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private String normalizar(String texto) {
        return texto.trim().toUpperCase();
    }

    /** CU 020. Busca las preguntas para la grilla con al menos un criterio. */
    @Transactional(readOnly = true)
    public List<PreguntaResumenDTO> buscarPreguntaPorTexto(String competencia, String factor, String nombrePregunta) {
        String filtroCompetencia = normalizarFiltro(competencia);
        String filtroFactor = normalizarFiltro(factor);
        String filtroPregunta = normalizarFiltro(nombrePregunta);

        if (filtroCompetencia == null && filtroFactor == null && filtroPregunta == null) {
            throw new ReglaNegocioException("Debe ingresar al menos un criterio de búsqueda.");
        }

        return daoFactory.crearPreguntaDAO()
                .buscarPreguntaPorTexto(filtroCompetencia, filtroFactor, filtroPregunta)
                .stream()
                .map(pregunta -> toResumenDTO(pregunta))
                .toList();
    }

    private String normalizarFiltro(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private PreguntaResumenDTO toResumenDTO(Pregunta pregunta) {
        Factor factor = pregunta.getFactor();
        return PreguntaResumenDTO.builder()
                .id(pregunta.getId())
                .nombre(pregunta.getNombre())
                .enunciado(pregunta.getEnunciado())
                .nombreFactor(factor.getNombre())
                .nombreCompetencia(factor.getCompetencia().getNombre())
                .build();
    }
}
