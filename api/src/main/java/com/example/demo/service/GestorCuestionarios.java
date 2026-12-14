package com.example.demo.service;

import com.example.demo.dto.CuestionarioDTO.BloqueCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.OpcionCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.PreguntaCuestionarioDTO;
import com.example.demo.dto.CuestionarioDTO.RespuestaPreguntaDTO;
import com.example.demo.exception.CuestionarioApiException;
import com.example.demo.model.*;
import com.example.demo.repository.CuestionarioRepository;
import com.example.demo.repository.FactorRepository;
import com.example.demo.repository.PreguntaRepository;
import com.example.demo.repository.RespuestaCuestionarioRepository;
import com.example.demo.repository.ResultadoRepository;
import com.example.demo.state.EstadoCompletado;
import com.example.demo.state.EstadoEnCurso;
import com.example.demo.state.EstadoIncompleto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GestorCuestionarios {

    private static final int DURACION_MINUTOS = 30;
    private static final int LONGITUD_MAXIMA_CLAVE = 8;

    private final CuestionarioRepository cuestionarioRepository;
    private final FactorRepository factorRepository;
    private final PreguntaRepository preguntaRepository;
    private final RespuestaCuestionarioRepository respuestaRepository;
    private final ResultadoRepository resultadoRepository;

    public GestorCuestionarios(
            CuestionarioRepository cuestionarioRepository,
            FactorRepository factorRepository,
            PreguntaRepository preguntaRepository,
            RespuestaCuestionarioRepository respuestaRepository,
            ResultadoRepository resultadoRepository
    ) {
        this.cuestionarioRepository = cuestionarioRepository;
        this.factorRepository = factorRepository;
        this.preguntaRepository = preguntaRepository;
        this.respuestaRepository = respuestaRepository;
        this.resultadoRepository = resultadoRepository;
    }

    @Transactional(noRollbackFor = CuestionarioApiException.class)
    public BloqueCuestionarioDTO validarClaveYObtenerBloque(String claveAcceso) {
        Cuestionario cuestionario = buscarCuestionario(claveAcceso);
        validarEstadoAcceso(cuestionario);
        List<RespuestaCuestionario> asignadas = obtenerPreguntasAsignadas(cuestionario);
        boolean retomado = cuestionario.getFechaInicio() != null
                || cuestionario.getBloqueActual() > 1;
        return construirBloque(cuestionario, asignadas, retomado);
    }

    @Transactional(noRollbackFor = CuestionarioApiException.class)
    public BloqueCuestionarioDTO iniciarCuestionario(String claveAcceso) {
        Cuestionario cuestionario = buscarCuestionario(claveAcceso);
        validarEstadoAcceso(cuestionario);
        List<RespuestaCuestionario> asignadas = obtenerPreguntasAsignadas(cuestionario);

        boolean retomado = "EN_CURSO".equalsIgnoreCase(cuestionario.getEstado());
        if (!retomado) {
            cuestionario.obtenerEstado().iniciar(cuestionario);
        }
        cuestionario.setUltimoIngreso(LocalDateTime.now());
        cuestionario.setCantAccesos(cuestionario.getCantAccesos() + 1);
        cuestionarioRepository.save(cuestionario);

        return construirBloque(cuestionario, asignadas, retomado);
    }

    @Transactional
    public ResultadoAvance avanzarBloque(
            String claveAcceso,
            int numeroBloque,
            List<RespuestaPreguntaDTO> respuestas
    ) {
        Cuestionario cuestionario = buscarCuestionario(claveAcceso);
        exigirEnCurso(cuestionario);
        validarNumeroBloque(cuestionario, numeroBloque);
        List<RespuestaCuestionario> asignadas = obtenerPreguntasAsignadas(cuestionario);
        List<RespuestaCuestionario> bloque = obtenerRespuestasDelBloque(cuestionario, asignadas);
        aplicarRespuestas(cuestionario, bloque, respuestas);

        if (tiempoAgotado(cuestionario)) {
            cuestionario.cambiarEstado(new EstadoIncompleto());
            cuestionarioRepository.save(cuestionario);
            return ResultadoAvance.error(
                    "TIEMPO_AGOTADO",
                    "Se ha cumplido el tiempo máximo para completar el cuestionario. Sus respuestas han sido guardadas y el estado actual del test es Incompleto."
            );
        }

        if (bloque.stream().anyMatch(respuesta -> respuesta.getOpcion() == null)) {
            throw new CuestionarioApiException("BLOQUE_INCOMPLETO", "Debe seleccionar una opción para continuar");
        }

        int totalBloques = calcularTotalBloques(cuestionario, asignadas.size());
        if (numeroBloque >= totalBloques) {
            completarCuestionario(cuestionario, asignadas);
            return ResultadoAvance.ok(new BloqueCuestionarioDTO(
                    cuestionario.getId(),
                    numeroBloque,
                    totalBloques,
                    0,
                    false,
                    List.of()
            ));
        }

        cuestionario.setBloqueActual(numeroBloque + 1);
        cuestionarioRepository.save(cuestionario);
        return ResultadoAvance.ok(construirBloque(cuestionario, asignadas, false));
    }

    @Transactional
    public void guardarProgresoParcial(
            String claveAcceso,
            int numeroBloque,
            List<RespuestaPreguntaDTO> respuestas,
            boolean tiempoAgotado
    ) {
        Cuestionario cuestionario = buscarCuestionario(claveAcceso);
        exigirEnCurso(cuestionario);
        validarNumeroBloque(cuestionario, numeroBloque);
        List<RespuestaCuestionario> asignadas = obtenerPreguntasAsignadas(cuestionario);
        List<RespuestaCuestionario> bloque = obtenerRespuestasDelBloque(cuestionario, asignadas);
        aplicarRespuestas(cuestionario, bloque, respuestas);

        if (tiempoAgotado) {
            cuestionario.cambiarEstado(new EstadoIncompleto());
        }
        cuestionarioRepository.save(cuestionario);
    }

    private Cuestionario buscarCuestionario(String claveAcceso) {
        if (claveAcceso == null || !claveAcceso.trim().matches("^[A-Za-z0-9]{1," + LONGITUD_MAXIMA_CLAVE + "}$")) {
            throw new CuestionarioApiException("ACCESO_DENEGADO", "La clave ingresada no existe");
        }
        return cuestionarioRepository.findByClaveIngresoWithEvaluacion(claveAcceso.trim())
                .orElseThrow(() -> new CuestionarioApiException("ACCESO_DENEGADO", "La clave ingresada no existe"));
    }

    private void validarEstadoAcceso(Cuestionario cuestionario) {
        String estado = cuestionario.getEstado();
        if ("COMPLETADO".equalsIgnoreCase(estado)) {
            throw new CuestionarioApiException("ACCESO_DENEGADO", "Usted ya ha completado este cuestionario");
        }
        if (!"ACTIVO".equalsIgnoreCase(estado) && !"EN_CURSO".equalsIgnoreCase(estado)) {
            throw new CuestionarioApiException("ACCESO_DENEGADO", "Este cuestionario no está disponible para responder");
        }
        if (tiempoAgotado(cuestionario)) {
            cuestionario.cambiarEstado(new EstadoIncompleto());
            cuestionarioRepository.save(cuestionario);
            throw new CuestionarioApiException(
                    "TIEMPO_AGOTADO",
                    "Se ha cumplido el tiempo máximo para completar el cuestionario."
            );
        }
    }

    private List<RespuestaCuestionario> obtenerPreguntasAsignadas(Cuestionario cuestionario) {
        List<RespuestaCuestionario> asignadas = respuestaRepository.findByCuestionarioId(cuestionario.getId());
        if (!asignadas.isEmpty()) {
            return asignadas;
        }

        List<CompetenciaRequerida> requeridas = cuestionario.getEvaluacion().getPuesto().getCompetenciasRequeridas();
        List<Long> idCompetencias = requeridas.stream()
                .map(CompetenciaRequerida::getCompetencia)
                .filter(Objects::nonNull)
                .map(Competencia::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (idCompetencias.isEmpty()) {
            throw new CuestionarioApiException("CUESTIONARIO_SIN_PREGUNTAS", "El cuestionario no tiene competencias configuradas");
        }

        Map<Long, List<Pregunta>> preguntasPorFactor = preguntaRepository
                .findCuestionarioQuestions(idCompetencias).stream()
                .filter(this::tieneOpcionesActivas)
                .collect(Collectors.groupingBy(p -> p.getFactor().getId(), LinkedHashMap::new, Collectors.toList()));

        List<Pregunta> seleccionadas = new ArrayList<>();
        for (Long idCompetencia : idCompetencias) {
            List<Factor> factores = factorRepository.findByCompetenciaIdAndActivoTrueOrderByNroOrdenAsc(idCompetencia);
            if (factores.isEmpty()) {
                throw new CuestionarioApiException(
                        "CUESTIONARIO_SIN_PREGUNTAS",
                        "La competencia no tiene factores activos configurados"
                );
            }
            for (Factor factor : factores) {
                List<Pregunta> preguntas = preguntasPorFactor.getOrDefault(factor.getId(), List.of());
                int cantidad = cuestionario.getCantPreguntasPorFactor();
                if (preguntas.size() < cantidad) {
                    throw new CuestionarioApiException(
                            "CUESTIONARIO_SIN_PREGUNTAS",
                            "No hay suficientes preguntas activas para el factor " + factor.getNombre()
                    );
                }
                Collections.shuffle(preguntas);
                seleccionadas.addAll(preguntas.subList(0, cantidad));
            }
        }

        if (seleccionadas.isEmpty()) {
            throw new CuestionarioApiException("CUESTIONARIO_SIN_PREGUNTAS", "El cuestionario no tiene preguntas disponibles");
        }

        List<RespuestaCuestionario> nuevas = new ArrayList<>();
        for (int i = 0; i < seleccionadas.size(); i++) {
            nuevas.add(RespuestaCuestionario.builder()
                    .cuestionario(cuestionario)
                    .pregunta(seleccionadas.get(i))
                    .numero(i + 1)
                    .build());
        }
        respuestaRepository.saveAll(nuevas);
        return nuevas;
    }

    private boolean tieneOpcionesActivas(Pregunta pregunta) {
        return pregunta.getOpciones() != null
                && pregunta.getOpciones().stream().anyMatch(o -> Boolean.TRUE.equals(o.getActivo()));
    }

    private List<RespuestaCuestionario> obtenerRespuestasDelBloque(
            Cuestionario cuestionario,
            List<RespuestaCuestionario> asignadas
    ) {
        int tamano = cuestionario.getCantPreguntasPorBloque();
        int desde = (cuestionario.getBloqueActual() - 1) * tamano + 1;
        int hasta = desde + tamano;
        return asignadas.stream()
                .filter(r -> r.getNumero() >= desde && r.getNumero() < hasta)
                .toList();
    }

    private void aplicarRespuestas(
            Cuestionario cuestionario,
            List<RespuestaCuestionario> bloque,
            List<RespuestaPreguntaDTO> respuestas
    ) {
        if (respuestas == null) {
            throw new CuestionarioApiException("RESPUESTAS_INVALIDAS", "Debe enviar las respuestas del bloque");
        }

        Map<Long, RespuestaCuestionario> porPregunta = bloque.stream()
                .collect(Collectors.toMap(r -> r.getPregunta().getId(), r -> r));
        Set<Long> procesadas = new HashSet<>();
        for (RespuestaPreguntaDTO respuesta : respuestas) {
            if (respuesta == null || respuesta.preguntaId() == null
                    || !procesadas.add(respuesta.preguntaId())) {
                throw new CuestionarioApiException("RESPUESTAS_INVALIDAS", "Las preguntas enviadas no son válidas");
            }
            RespuestaCuestionario asignada = porPregunta.get(respuesta.preguntaId());
            if (asignada == null) {
                throw new CuestionarioApiException("RESPUESTAS_INVALIDAS", "La pregunta no pertenece al bloque actual");
            }
            if (respuesta.opcionId() == null) {
                asignada.setOpcion(null);
                continue;
            }

            OpcionRespuesta opcion = asignada.getPregunta().getOpciones().stream()
                    .filter(o -> o.getId().equals(respuesta.opcionId()) && Boolean.TRUE.equals(o.getActivo()))
                    .findFirst()
                    .orElseThrow(() -> new CuestionarioApiException(
                            "RESPUESTAS_INVALIDAS",
                            "La opción seleccionada no pertenece a la pregunta"
                    ));
            asignada.setOpcion(opcion);
        }
        respuestaRepository.saveAll(bloque);
    }

    private void validarNumeroBloque(Cuestionario cuestionario, int numeroBloque) {
        if (numeroBloque != cuestionario.getBloqueActual()) {
            throw new CuestionarioApiException("BLOQUE_INVALIDO", "El bloque solicitado no es el bloque actual");
        }
    }

    private void exigirEnCurso(Cuestionario cuestionario) {
        if (!"EN_CURSO".equalsIgnoreCase(cuestionario.getEstado())) {
            throw new CuestionarioApiException("ACCESO_DENEGADO", "El cuestionario no está iniciado");
        }
    }

    private BloqueCuestionarioDTO construirBloque(
            Cuestionario cuestionario,
            List<RespuestaCuestionario> asignadas,
            boolean retomado
    ) {
        List<RespuestaCuestionario> bloque = obtenerRespuestasDelBloque(cuestionario, asignadas);
        List<PreguntaCuestionarioDTO> preguntas = bloque.stream()
                .map(r -> new PreguntaCuestionarioDTO(
                        r.getPregunta().getId(),
                        r.getNumero(),
                        r.getPregunta().getEnunciado(),
                        r.getOpcion() == null ? null : r.getOpcion().getId(),
                        r.getPregunta().getOpciones().stream()
                                .filter(o -> Boolean.TRUE.equals(o.getActivo()))
                                .sorted(Comparator.comparing(OpcionRespuesta::getOrden))
                                .map(o -> new OpcionCuestionarioDTO(o.getId(), o.getTexto()))
                                .toList()
                ))
                .toList();
        return new BloqueCuestionarioDTO(
                cuestionario.getId(),
                cuestionario.getBloqueActual(),
                calcularTotalBloques(cuestionario, asignadas.size()),
                segundosRestantes(cuestionario),
                retomado,
                preguntas
        );
    }

    private int calcularTotalBloques(Cuestionario cuestionario, int cantidadPreguntas) {
        return Math.max(1, (int) Math.ceil((double) cantidadPreguntas / cuestionario.getCantPreguntasPorBloque()));
    }

    private long segundosRestantes(Cuestionario cuestionario) {
        if (cuestionario.getFechaInicio() == null) {
            return Duration.ofMinutes(DURACION_MINUTOS).toSeconds();
        }
        LocalDateTime fin = cuestionario.getFechaInicio().plusMinutes(DURACION_MINUTOS);
        return Math.max(0, Duration.between(LocalDateTime.now(), fin).getSeconds());
    }

    private boolean tiempoAgotado(Cuestionario cuestionario) {
        return cuestionario.getFechaInicio() != null && segundosRestantes(cuestionario) == 0;
    }

    private void completarCuestionario(Cuestionario cuestionario, List<RespuestaCuestionario> asignadas) {
        if (asignadas.stream().anyMatch(r -> r.getOpcion() == null)) {
            throw new CuestionarioApiException("BLOQUE_INCOMPLETO", "Debe responder todas las preguntas para completar");
        }

        Map<Long, List<RespuestaCuestionario>> porCompetencia = asignadas.stream()
                .collect(Collectors.groupingBy(r -> r.getPregunta().getFactor().getCompetencia().getId()));
        List<CompetenciaRequerida> requeridas = cuestionario.getEvaluacion().getPuesto().getCompetenciasRequeridas();
        List<ResultadoCompetencia> detalles = new ArrayList<>();
        double sumaPuntajesCompetencia = 0;
        boolean cumpleMinimos = true;

        for (CompetenciaRequerida requerida : requeridas) {
            Competencia competencia = requerida.getCompetencia();
            List<RespuestaCuestionario> respuestasCompetencia = porCompetencia.getOrDefault(competencia.getId(), List.of());
            if (respuestasCompetencia.isEmpty()) {
                throw new CuestionarioApiException(
                        "CUESTIONARIO_SIN_PREGUNTAS",
                        "No hay preguntas asignadas para la competencia " + competencia.getNombre()
                );
            }

            double puntaje = respuestasCompetencia.stream()
                    .mapToDouble(r -> r.getOpcion().getPuntaje())
                    .average()
                    .orElse(0);
            boolean cumple = puntaje >= requerida.getPuntajeMinimo();
            sumaPuntajesCompetencia += puntaje;
            cumpleMinimos &= cumple;
            detalles.add(ResultadoCompetencia.builder()
                    .puntajeObtenido(puntaje)
                    .cumpleMinimo(cumple)
                    .competencia(competencia)
                    .build());
        }

        Resultado resultado = Resultado.builder()
                .activo(true)
                .cumplimiento(cumpleMinimos)
                .puntajeTotal(sumaPuntajesCompetencia / requeridas.size())
                .cuestionario(cuestionario)
                .detallesCompetencia(detalles)
                .build();
        detalles.forEach(detalle -> detalle.setResultado(resultado));
        resultadoRepository.save(resultado);

        cuestionario.cambiarEstado(new EstadoCompletado());
        cuestionarioRepository.save(cuestionario);
    }

    public record ResultadoAvance(BloqueCuestionarioDTO bloque, String code, String message) {
        static ResultadoAvance ok(BloqueCuestionarioDTO bloque) {
            return new ResultadoAvance(bloque, null, null);
        }

        static ResultadoAvance error(String code, String message) {
            return new ResultadoAvance(null, code, message);
        }
    }
}
