package com.example.demo.service;

import com.example.demo.dao.*;
import com.example.demo.dto.*;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.*;
import com.example.demo.state.EstadoActivo;
import com.example.demo.strategy.EstrategiaExportacion;
import com.example.demo.strategy.ExportacionCsvStrategy;
import com.example.demo.strategy.ExportacionExcelStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GestorEvaluaciones {

    private static final String CARACTERES_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD_CLAVE = 8;
    private static final int MIN_PREGUNTAS_POR_FACTOR = 2;

    private final CandidatoDAO candidatoDAO;
    private final PuestoDAO puestoDAO;
    private final FactorDAO factorDAO;
    private final PreguntaDAO preguntaDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final ConsultorDAO consultorDAO;
    private final SecureRandom secureRandom = new SecureRandom();

    private EstrategiaExportacion estrategiaExportacion;

    public GestorEvaluaciones(DAOFactory daoFactory) {
        this.candidatoDAO = daoFactory.crearCandidatoDAO();
        this.puestoDAO = daoFactory.crearPuestoDAO();
        this.factorDAO = daoFactory.crearFactorDAO();
        this.preguntaDAO = daoFactory.crearPreguntaDAO();
        this.cuestionarioDAO = daoFactory.crearCuestionarioDAO();
        this.evaluacionDAO = daoFactory.crearEvaluacionDAO();
        this.consultorDAO = daoFactory.crearConsultorDAO();
        this.estrategiaExportacion = new ExportacionExcelStrategy();
    }

    public void setEstrategiaExportacion(EstrategiaExportacion estrategiaExportacion) {
        this.estrategiaExportacion = estrategiaExportacion;
    }

    /**
     * CU 025 - Pasos 2 y 3: Búsqueda de candidatos por apellido, nombre y/o número.
     */
    public List<CandidatoEvaluacionDTO> buscarCandidatos(String apellido, String nombre, Long nroCandidato) {
        return candidatoDAO.buscarCandidatos(apellido, nombre, nroCandidato).stream()
                .map(this::toCandidatoDTO)
                .toList();
    }

    /**
     * CU 025 - Paso 6 (Flujo 6.A): Verifica mediante Patrón State si algún candidato
     * tiene un cuestionario en estado ACTIVO o EN_CURSO.
     */
    public ValidacionCandidatosDTO validarCandidatos(List<Long> nrosCandidatos) {
        if (nrosCandidatos == null || nrosCandidatos.isEmpty()) {
            throw new ReglaNegocioException("Debe seleccionar uno o más candidatos para evaluar.");
        }

        List<Long> nrosUnicos = nrosCandidatos.stream().distinct().toList();
        List<Candidato> candidatos = candidatoDAO.buscarPorNumeros(nrosUnicos);
        if (candidatos.size() != nrosUnicos.size()) {
            throw new ReglaNegocioException("Uno o más candidatos seleccionados no existen o fueron eliminados.");
        }

        List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorCandidatos(nrosUnicos);
        List<CandidatoBloqueadoDTO> bloqueados = cuestionarios.stream()
                .filter(Cuestionario::bloqueaNuevaEvaluacion)
                .map(c -> CandidatoBloqueadoDTO.builder()
                        .nroCandidato(c.getCandidato().getNroCandidato())
                        .apellido(c.getCandidato().getApellido())
                        .nombre(c.getCandidato().getNombre())
                        .tipoDocumento(c.getCandidato().getTipoDocumento())
                        .nroDocumento(c.getCandidato().getNroDocumento())
                        .estadoCuestionario(c.obtenerEstado().getNombreEstado())
                        .puestoActual(c.getEvaluacion() != null && c.getEvaluacion().getPuesto() != null
                                ? c.getEvaluacion().getPuesto().getNombre()
                                : "SIN PUESTO")
                        .build())
                .toList();

        if (!bloqueados.isEmpty()) {
            return ValidacionCandidatosDTO.builder()
                    .valido(false)
                    .mensaje("Los siguientes candidatos tienen un cuestionario ACTIVO o EN_CURSO y no pueden ser evaluados nuevamente.")
                    .candidatosBloqueados(bloqueados)
                    .build();
        }

        return ValidacionCandidatosDTO.builder()
                .valido(true)
                .mensaje("Todos los candidatos están habilitados para ser evaluados.")
                .candidatosBloqueados(List.of())
                .build();
    }

    /**
     * CU 025 - Paso 8 (Flujo 8.A): Verifica que el puesto posea competencias requeridas
     * y que cada factor activo de cada competencia tenga al menos 2 preguntas activas.
     */
    public ValidacionPuestoDTO validarPuestoParaEvaluacion(String codigoPuesto) {
        if (codigoPuesto == null || codigoPuesto.isBlank()) {
            throw new ReglaNegocioException("Debe seleccionar un puesto para evaluar.");
        }

        Puesto puesto = puestoDAO.buscarPorCodigo(codigoPuesto.trim())
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .orElseThrow(() -> new ReglaNegocioException("El puesto seleccionado no existe o está inactivo."));

        List<CompetenciaRequerida> requeridas = puesto.getCompetenciasRequeridas();
        if (requeridas == null || requeridas.isEmpty()) {
            throw new ReglaNegocioException("El puesto seleccionado no tiene competencias requeridas configuradas.");
        }

        List<CompetenciaRequeridaDTO> evaluables = new ArrayList<>();
        List<CompetenciaNoEvaluadaDTO> noEvaluables = new ArrayList<>();

        for (CompetenciaRequerida cr : requeridas) {
            Competencia comp = cr.getCompetencia();
            if (comp == null || !Boolean.TRUE.equals(comp.getActivo())) {
                noEvaluables.add(CompetenciaNoEvaluadaDTO.builder()
                        .idCompetencia(comp != null ? comp.getId() : null)
                        .nombreCompetencia(comp != null ? comp.getNombre() : "DESCONOCIDA")
                        .motivo("La competencia se encuentra inactiva.")
                        .build());
                continue;
            }

            List<Factor> factoresActivos = factorDAO.obtenerFactoresPorCompetencia(comp.getId()).stream()
                    .filter(f -> Boolean.TRUE.equals(f.getActivo()))
                    .toList();

            if (factoresActivos.isEmpty()) {
                noEvaluables.add(CompetenciaNoEvaluadaDTO.builder()
                        .idCompetencia(comp.getId())
                        .nombreCompetencia(comp.getNombre())
                        .motivo("La competencia no posee factores activos.")
                        .build());
                continue;
            }

            Optional<Factor> factorInsuficiente = factoresActivos.stream()
                    .filter(f -> preguntaDAO.contarPreguntasActivasPorFactor(f.getId()) < MIN_PREGUNTAS_POR_FACTOR)
                    .findFirst();

            if (factorInsuficiente.isPresent()) {
                noEvaluables.add(CompetenciaNoEvaluadaDTO.builder()
                        .idCompetencia(comp.getId())
                        .nombreCompetencia(comp.getNombre())
                        .motivo("El factor '" + factorInsuficiente.get().getNombre() + "' posee menos de 2 preguntas activas.")
                        .build());
            } else {
                evaluables.add(CompetenciaRequeridaDTO.builder()
                        .idCompetencia(comp.getId())
                        .nombreCompetencia(comp.getNombre())
                        .tipoCompetencia(comp.getTipo())
                        .puntajeMinimo(cr.getPuntajeMinimo())
                        .build());
            }
        }

        boolean esEvaluable = noEvaluables.isEmpty();
        return ValidacionPuestoDTO.builder()
                .evaluable(esEvaluable)
                .mensaje(esEvaluable
                        ? "Todas las competencias del puesto cumplen los requisitos para ser evaluadas."
                        : "Existen competencias del puesto que no pueden ser evaluadas.")
                .codigoPuesto(puesto.getCodigo())
                .nombrePuesto(puesto.getNombre())
                .nombreEmpresa(puesto.getEmpresa() != null ? puesto.getEmpresa().getNombre() : "")
                .competenciasEvaluables(evaluables)
                .competenciasNoEvaluables(noEvaluables)
                .build();
    }

    /**
     * CU 025 - Paso 10: Genera claves alfanuméricas de ingreso únicas para los candidatos seleccionados.
     */
    public List<CandidatoClaveDTO> generarClavesAcceso(List<Long> nrosCandidatos) {
        ValidacionCandidatosDTO validacion = validarCandidatos(nrosCandidatos);
        if (!validacion.isValido()) {
            throw new ReglaNegocioException(validacion.getMensaje());
        }

        List<Long> nrosUnicos = nrosCandidatos.stream().distinct().toList();
        Map<Long, Candidato> mapaCandidatos = candidatoDAO.buscarPorNumeros(nrosUnicos).stream()
                .collect(Collectors.toMap(Candidato::getNroCandidato, c -> c));

        Set<String> clavesEnLote = new HashSet<>();
        List<CandidatoClaveDTO> resultado = new ArrayList<>();

        for (Long nro : nrosUnicos) {
            Candidato c = mapaCandidatos.get(nro);
            String clave = generarClaveUnica(clavesEnLote);
            clavesEnLote.add(clave);

            resultado.add(CandidatoClaveDTO.builder()
                    .nroCandidato(c.getNroCandidato())
                    .apellido(c.getApellido())
                    .nombre(c.getNombre())
                    .tipoDocumento(c.getTipoDocumento())
                    .nroDocumento(c.getNroDocumento())
                    .claveIngreso(clave)
                    .estado("ACTIVO")
                    .build());
        }
        return resultado;
    }

    /**
     * CU 025 - Pasos 12 y 13: Confirma la evaluación, persiste Evaluación y crea un Cuestionario
     * en estado ACTIVO (Patrón State) para cada candidato.
     */
    @Transactional
    public EvaluacionCreadaDTO evaluarCandidatos(EvaluarCandidatosRequestDTO request) {
        if (request == null || request.getCandidatos() == null || request.getCandidatos().isEmpty()) {
            throw new ReglaNegocioException("Debe indicar el puesto y al menos un candidato para confirmar la evaluación.");
        }

        List<Long> nrosCandidatos = request.getCandidatos().stream()
                .map(CandidatoClaveDTO::getNroCandidato)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        ValidacionCandidatosDTO valCandidatos = validarCandidatos(nrosCandidatos);
        if (!valCandidatos.isValido()) {
            throw new ReglaNegocioException(valCandidatos.getMensaje());
        }

        ValidacionPuestoDTO valPuesto = validarPuestoParaEvaluacion(request.getCodigoPuesto());
        if (!valPuesto.isEvaluable()) {
            throw new ReglaNegocioException(valPuesto.getMensaje());
        }

        Puesto puesto = puestoDAO.buscarPorCodigo(request.getCodigoPuesto().trim())
                .orElseThrow(() -> new ReglaNegocioException("No se encontró el puesto indicado."));

        Consultor consultor = (request.getIdConsultor() != null
                ? consultorDAO.buscarPorId(request.getIdConsultor())
                : consultorDAO.obtenerConsultorPorDefecto())
                .orElseThrow(() -> new ReglaNegocioException("No se encontró un consultor válido para registrar la evaluación."));

        LocalDateTime ahora = LocalDateTime.now();
        String nombreEval = (request.getNombreEvaluacion() != null && !request.getNombreEvaluacion().isBlank())
                ? request.getNombreEvaluacion().trim().toUpperCase()
                : "EVALUACION " + puesto.getNombre() + " - " + ahora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        Evaluacion evaluacion = Evaluacion.builder()
                .nombre(nombreEval)
                .fechaCreacion(ahora)
                .puesto(puesto)
                .consultor(consultor)
                .build();
        Evaluacion evaluacionGuardada = evaluacionDAO.guardar(evaluacion);

        Map<Long, Candidato> mapaCandidatos = candidatoDAO.buscarPorNumeros(nrosCandidatos).stream()
                .collect(Collectors.toMap(Candidato::getNroCandidato, c -> c));

        Set<String> clavesUsadas = new HashSet<>();
        List<CandidatoClaveDTO> candidatosCreados = new ArrayList<>();

        for (CandidatoClaveDTO item : request.getCandidatos()) {
            Candidato candidato = mapaCandidatos.get(item.getNroCandidato());
            String clave = (item.getClaveIngreso() != null && !item.getClaveIngreso().isBlank())
                    ? item.getClaveIngreso().trim().toUpperCase()
                    : generarClaveUnica(clavesUsadas);
            clavesUsadas.add(clave);

            Cuestionario cuestionario = Cuestionario.builder()
                    .cantPreguntasPorFactor(2)
                    .cantPreguntasPorBloque(5)
                    .fechaCambioEstado(ahora)
                    .claveIngreso(clave)
                    .cantAccesos(0)
                    .evaluacion(evaluacionGuardada)
                    .candidato(candidato)
                    .build();
            // Inicialización mediante Patrón State
            cuestionario.cambiarEstado(new EstadoActivo());

            cuestionarioDAO.guardar(cuestionario);

            candidatosCreados.add(CandidatoClaveDTO.builder()
                    .nroCandidato(candidato.getNroCandidato())
                    .apellido(candidato.getApellido())
                    .nombre(candidato.getNombre())
                    .tipoDocumento(candidato.getTipoDocumento())
                    .nroDocumento(candidato.getNroDocumento())
                    .claveIngreso(clave)
                    .estado(cuestionario.obtenerEstado().getNombreEstado())
                    .build());
        }

        return EvaluacionCreadaDTO.builder()
                .idEvaluacion(evaluacionGuardada.getId())
                .nombreEvaluacion(evaluacionGuardada.getNombre())
                .codigoPuesto(puesto.getCodigo())
                .nombrePuesto(puesto.getNombre())
                .nombreEmpresa(puesto.getEmpresa() != null ? puesto.getEmpresa().getNombre() : "")
                .fechaCreacion(evaluacionGuardada.getFechaCreacion())
                .candidatos(candidatosCreados)
                .build();
    }

    /**
     * CU 025 - Paso 15: Exporta la nómina de candidatos y claves usando el Patrón Strategy.
     */
    @Transactional(readOnly = true)
    public ArchivoExportado exportNominaEvaluacion(Long idEvaluacion, String formato) {
        Evaluacion evaluacion = evaluacionDAO.buscarPorId(idEvaluacion)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró la evaluación solicitada."));

        List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorPuestoYEvaluacion(
                evaluacion.getPuesto().getCodigo(), idEvaluacion);

        List<CandidatoClaveDTO> filas = cuestionarios.stream()
                .map(c -> CandidatoClaveDTO.builder()
                        .nroCandidato(c.getCandidato().getNroCandidato())
                        .apellido(c.getCandidato().getApellido())
                        .nombre(c.getCandidato().getNombre())
                        .tipoDocumento(c.getCandidato().getTipoDocumento())
                        .nroDocumento(c.getCandidato().getNroDocumento())
                        .claveIngreso(c.getClaveIngreso())
                        .estado(c.obtenerEstado().getNombreEstado())
                        .build())
                .toList();

        EvaluacionCreadaDTO dto = EvaluacionCreadaDTO.builder()
                .idEvaluacion(evaluacion.getId())
                .nombreEvaluacion(evaluacion.getNombre())
                .codigoPuesto(evaluacion.getPuesto().getCodigo())
                .nombrePuesto(evaluacion.getPuesto().getNombre())
                .nombreEmpresa(evaluacion.getPuesto().getEmpresa() != null ? evaluacion.getPuesto().getEmpresa().getNombre() : "")
                .fechaCreacion(evaluacion.getFechaCreacion())
                .candidatos(filas)
                .build();

        if ("CSV".equalsIgnoreCase(formato)) {
            setEstrategiaExportacion(new ExportacionCsvStrategy());
        } else {
            setEstrategiaExportacion(new ExportacionExcelStrategy());
        }

        byte[] contenido = estrategiaExportacion.exportar(dto);
        String nombreArchivo = "nomina_evaluacion_" + idEvaluacion + "." + estrategiaExportacion.getExtension();
        return new ArchivoExportado(contenido, nombreArchivo, estrategiaExportacion.getContentType());
    }

    private String generarClaveUnica(Set<String> clavesEnLote) {
        String clave;
        do {
            StringBuilder sb = new StringBuilder(LONGITUD_CLAVE);
            for (int i = 0; i < LONGITUD_CLAVE; i++) {
                sb.append(CARACTERES_CLAVE.charAt(secureRandom.nextInt(CARACTERES_CLAVE.length())));
            }
            clave = sb.toString();
        } while (clavesEnLote.contains(clave) || cuestionarioDAO.existeClaveVigente(clave));
        return clave;
    }

    private CandidatoEvaluacionDTO toCandidatoDTO(Candidato c) {
        return CandidatoEvaluacionDTO.builder()
                .nroCandidato(c.getNroCandidato())
                .apellido(c.getApellido())
                .nombre(c.getNombre())
                .tipoDocumento(c.getTipoDocumento())
                .nroDocumento(c.getNroDocumento())
                .email(c.getEmail())
                .build();
    }

    public record ArchivoExportado(byte[] contenido, String nombreArchivo, String contentType) {
    }
}
