package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.PreguntaDAO;
import com.example.demo.dto.ModificarPreguntaRequestDTO;
import com.example.demo.dto.OpcionRespuestaDTO;
import com.example.demo.dto.PreguntaDTO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Gestión de preguntas (CU 020), alta (CU 021), modificación (CU 022) y baja lógica (CU 023).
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
    private final ServicioAuditoria servicioAuditoria;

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
        validarOmisiones(competencia, factor, nombre, enunciado, conjunto == null ? null : conjunto.getId(), opciones);
        String nombreMayus = normalizar(nombre);
        String enunciadoMayus = normalizar(enunciado);
        String descripcionMayus = esVacio(descripcion) ? null : normalizar(descripcion);
        validarLongitudes(nombreMayus, enunciadoMayus, descripcionMayus);

        Competencia competenciaReal = daoFactory.crearCompetenciaDAO().buscarPorId(competencia.getId()).orElse(null);
        Factor factorReal = daoFactory.crearFactorDAO().obtenerPorId(factor.getId()).orElse(null);
        ConjuntoOpciones conjuntoReal = daoFactory.crearOpcionRespuestaDAO().obtenerPorId(conjunto.getId()).orElse(null);
        validarReferencias(competenciaReal, factorReal, conjuntoReal);
        validarPonderaciones(opciones, conjuntoReal);
        validarDuplicados(factorReal.getId(), nombreMayus, enunciadoMayus, null);

        Pregunta pregunta = Pregunta.builder()
                .nombre(nombreMayus)
                .enunciado(enunciadoMayus)
                .descripcion(descripcionMayus)
                .tipo(tipoPregunta == null ? TipoPregunta.OPCION_MULTIPLE : tipoPregunta)
                .activo(true)
                .factor(factorReal)
                .conjuntoOpciones(conjuntoReal)
                .build();

        sincronizarOpciones(pregunta, opciones);
        daoFactory.crearPreguntaDAO().crearPregunta(pregunta);
        return pregunta;
    }

    /** CU 022. El factor, la competencia y el tipo se conservan de la pregunta original. */
    @Transactional
    public PreguntaDTO modificarPregunta(Long idPregunta, ModificarPreguntaRequestDTO datos) {
        Pregunta pregunta = obtenerPreguntaActiva(idPregunta);
        if (datos == null) {
            throw new ReglaNegocioException("Debe ingresar los datos de la pregunta.");
        }

        Factor factor = pregunta.getFactor();
        Competencia competencia = factor.getCompetencia();
        List<OpcionRespuesta> opciones = datos.getPonderaciones() == null ? List.of()
                : datos.getPonderaciones().stream()
                        .map(p -> p == null ? null : OpcionRespuesta.builder()
                                .orden(p.getOrden()).puntaje(p.getPuntaje()).build())
                        .toList();
        validarOmisiones(competencia, factor, datos.getNombre(), datos.getEnunciado(),
                datos.getIdConjuntoOpciones(), opciones);

        String nombre = normalizar(datos.getNombre());
        String enunciado = normalizar(datos.getEnunciado());
        String descripcion = esVacio(datos.getDescripcion()) ? null : normalizar(datos.getDescripcion());
        validarLongitudes(nombre, enunciado, descripcion);

        ConjuntoOpciones conjunto = daoFactory.crearOpcionRespuestaDAO()
                .obtenerPorId(datos.getIdConjuntoOpciones()).orElse(null);
        validarReferencias(competencia, factor, conjunto);
        validarPonderaciones(opciones, conjunto);
        validarDuplicados(factor.getId(), nombre, enunciado, idPregunta);

        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(descripcion);
        pregunta.setConjuntoOpciones(conjunto);
        sincronizarOpciones(pregunta, opciones);
        daoFactory.crearPreguntaDAO().modificarPregunta(pregunta);
        return toDTO(pregunta);
    }

    /** CU 023. Registra la baja lógica y devuelve el nombre para el mensaje de confirmación. */
    @Transactional
    public String darDeBajaPregunta(Long idPregunta, String usuario) {
        if (esVacio(usuario)) {
            throw new ReglaNegocioException("Debe indicar el usuario responsable de la operación.");
        }

        Pregunta pregunta = obtenerPreguntaActiva(idPregunta);
        daoFactory.crearPreguntaDAO().eliminarPregunta(idPregunta);

        String detalle = "Baja de la pregunta '%s' (ID %d)".formatted(pregunta.getNombre(), idPregunta);
        servicioAuditoria.registrarAuditoria(detalle, "Pregunta", usuario);
        return pregunta.getNombre();
    }

    /** Reutiliza cada posición activa para evitar dos opciones con el mismo orden al guardar. */
    private void sincronizarOpciones(Pregunta pregunta, List<OpcionRespuesta> ponderaciones) {
        Map<Integer, Double> puntajes = ponderaciones.stream()
                .collect(Collectors.toMap(OpcionRespuesta::getOrden, OpcionRespuesta::getPuntaje));
        Map<Integer, OpcionRespuesta> activas = new HashMap<>();
        for (OpcionRespuesta opcion : pregunta.getOpciones()) {
            if (Boolean.TRUE.equals(opcion.getActivo())) {
                activas.put(opcion.getOrden(), opcion);
            }
        }

        List<ItemConjunto> items = pregunta.getConjuntoOpciones().getItems().stream()
                .sorted(Comparator.comparing(ItemConjunto::getOrden))
                .toList();
        for (ItemConjunto item : items) {
            OpcionRespuesta opcion = activas.remove(item.getOrden());
            if (opcion == null) {
                opcion = OpcionRespuesta.builder().orden(item.getOrden()).activo(true).build();
                pregunta.agregarOpcion(opcion);
            }
            opcion.setTexto(item.getDescripcion());
            opcion.setPuntaje(puntajes.get(item.getOrden()));
        }
        // Si el nuevo conjunto es más corto, se conservan las filas sobrantes como bajas lógicas.
        activas.values().forEach(opcion -> opcion.setActivo(false));
    }

    /** Flujo 2.A: junta todas las omisiones. */
    private void validarOmisiones(Competencia competencia, Factor factor, String nombre, String enunciado,
                                  Long idConjunto, List<OpcionRespuesta> opciones) {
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
        if (idConjunto == null) {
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

    /** Flujo 2.B: se controla el texto normalizado que se va a guardar. */
    private void validarLongitudes(String nombre, String enunciado, String descripcion) {
        List<String> excesos = new ArrayList<>();
        if (nombre.length() > MAX_NOMBRE) {
            excesos.add("El campo Nombre de Pregunta no puede superar los " + MAX_NOMBRE + " caracteres.");
        }
        if (enunciado.length() > MAX_ENUNCIADO) {
            excesos.add("El campo Pregunta no puede superar los " + MAX_ENUNCIADO + " caracteres.");
        }
        if (descripcion != null && descripcion.length() > MAX_DESCRIPCION) {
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

        for (OpcionRespuesta opcion : opciones) {
            double puntaje = opcion.getPuntaje();
            if (!Double.isFinite(puntaje) || puntaje < 0) {
                errores.add("El puntaje de la opción " + opcion.getOrden() + " debe ser un número mayor o igual a 0.");
            } else if (puntaje > PUNTAJE_TOTAL) {
                errores.add("El puntaje de la opción " + opcion.getOrden() + " no puede superar los 10 puntos.");
            }
        }
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(errores);
        }

        double suma = opciones.stream().mapToDouble(OpcionRespuesta::getPuntaje).sum();
        if (Math.abs(suma - PUNTAJE_TOTAL) > TOLERANCIA) {
            throw new ReglaNegocioException("Los puntajes deben sumar " + (int) PUNTAJE_TOTAL
                    + " y actualmente suman " + formatear(suma) + ".");
        }
    }

    /** Flujo 2.C. En el alta se consideran todas las activas y en la edición se excluye la actual. */
    private void validarDuplicados(Long idFactor, String nombre, String enunciado, Long idExcluir) {
        PreguntaDAO dao = daoFactory.crearPreguntaDAO();
        boolean nombreRepetido = idExcluir == null
                ? dao.existePorNombreEnFactor(idFactor, nombre)
                : dao.existeOtraConNombreEnFactor(idFactor, nombre, idExcluir);
        boolean enunciadoRepetido = idExcluir == null
                ? dao.existePorEnunciadoEnFactor(idFactor, enunciado)
                : dao.existeOtraConEnunciadoEnFactor(idFactor, enunciado, idExcluir);
        List<String> errores = new ArrayList<>();
        if (nombreRepetido) {
            errores.add("El nombre de pregunta '" + nombre + "' ya existe para la competencia y el factor seleccionados.");
        }
        if (enunciadoRepetido) {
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

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private String normalizar(String texto) {
        return texto.trim().toUpperCase(Locale.ROOT);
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

    /** CU 022. Carga los datos actuales del formulario dentro de la transacción de lectura. */
    @Transactional(readOnly = true)
    public PreguntaDTO obtenerPreguntaPorId(Long idPregunta) {
        return toDTO(obtenerPreguntaActiva(idPregunta));
    }

    private Pregunta obtenerPreguntaActiva(Long idPregunta) {
        if (idPregunta == null || idPregunta <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una pregunta válida.");
        }

        // La pregunta debe seguir disponible con los mismos criterios que en la grilla del CU 020.
        return daoFactory.crearPreguntaDAO().obtenerPorId(idPregunta)
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .filter(p -> Boolean.TRUE.equals(p.getFactor().getActivo()))
                .filter(p -> Boolean.TRUE.equals(p.getFactor().getCompetencia().getActivo()))
                .orElseThrow(() -> new ReglaNegocioException("La pregunta seleccionada no existe o está inactiva."));
    }

    private PreguntaDTO toDTO(Pregunta pregunta) {
        Factor factor = pregunta.getFactor();
        Competencia competencia = factor.getCompetencia();
        ConjuntoOpciones conjunto = pregunta.getConjuntoOpciones();
        List<OpcionRespuestaDTO> opciones = pregunta.getOpciones().stream()
                .filter(opcion -> Boolean.TRUE.equals(opcion.getActivo()))
                .sorted(Comparator.comparing(OpcionRespuesta::getOrden))
                .map(opcion -> OpcionRespuestaDTO.builder()
                        .id(opcion.getId())
                        .texto(opcion.getTexto())
                        .puntaje(opcion.getPuntaje())
                        .orden(opcion.getOrden())
                        .build())
                .toList();

        return PreguntaDTO.builder()
                .id(pregunta.getId())
                .nombre(pregunta.getNombre())
                .enunciado(pregunta.getEnunciado())
                .descripcion(pregunta.getDescripcion())
                .tipo(pregunta.getTipo().name())
                .idCompetencia(competencia.getId())
                .nombreCompetencia(competencia.getNombre())
                .idFactor(factor.getId())
                .nombreFactor(factor.getNombre())
                .idConjuntoOpciones(conjunto.getId())
                .nombreConjuntoOpciones(conjunto.getNombre())
                .opciones(opciones)
                .build();
    }
}
