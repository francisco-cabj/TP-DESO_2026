package com.example.demo.service;

import com.example.demo.bridge.*;
import com.example.demo.dao.CuestionarioDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.EvaluacionDAO;
import com.example.demo.dao.PuestoDAO;
import com.example.demo.dto.*;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GestorReportes {

    private final DAOFactory daoFactory;

    /**
     * Lista puestos con resumen de evaluaciones y candidatos para seleccionar en CU 028.
     */
    @Transactional(readOnly = true)
    public List<PuestoResumenMeritoDTO> listarPuestosParaMerito(String codigo, String nombre, String empresa) {
        PuestoDAO puestoDAO = daoFactory.crearPuestoDAO();
        EvaluacionDAO evaluacionDAO = daoFactory.crearEvaluacionDAO();
        CuestionarioDAO cuestionarioDAO = daoFactory.crearCuestionarioDAO();

        return puestoDAO.buscarPuestos(codigo, nombre, empresa).stream()
                .map(p -> {
                    List<Evaluacion> evals = evaluacionDAO.listarPorPuesto(p.getCodigo());
                    List<Cuestionario> cuest = cuestionarioDAO.buscarPorPuesto(p.getCodigo());
                    long completados = cuest.stream()
                            .filter(c -> "COMPLETADO".equalsIgnoreCase(c.getEstado()))
                            .count();

                    return PuestoResumenMeritoDTO.builder()
                            .codigo(p.getCodigo())
                            .nombre(p.getNombre())
                            .nombreEmpresa(p.getEmpresa() != null ? p.getEmpresa().getNombre() : "")
                            .cantidadEvaluaciones(evals.size())
                            .cantidadCandidatos(cuest.size())
                            .cantidadCompletados((int) completados)
                            .build();
                })
                .toList();
    }

    /**
     * Lista las evaluaciones realizadas para un puesto específico.
     */
    @Transactional(readOnly = true)
    public List<EvaluacionDTO> listarEvaluacionesPorPuesto(String codigoPuesto) {
        PuestoDAO puestoDAO = daoFactory.crearPuestoDAO();
        EvaluacionDAO evaluacionDAO = daoFactory.crearEvaluacionDAO();

        Puesto puesto = puestoDAO.buscarPorCodigo(codigoPuesto)
                .orElseThrow(() -> new ReglaNegocioException("El puesto seleccionado no existe."));

        return evaluacionDAO.listarPorPuesto(puesto.getCodigo()).stream()
                .map(e -> EvaluacionDTO.builder()
                        .id(e.getId())
                        .nombre(e.getNombre())
                        .fechaCreacion(e.getFechaCreacion())
                        .codigoPuesto(puesto.getCodigo())
                        .nombrePuesto(puesto.getNombre())
                        .build())
                .toList();
    }

    /**
     * Emisión vía Bridge en formato JSON estructurado (para frontend Next.js).
     */
    @Transactional(readOnly = true)
    public OrdenMeritoDTO emitirOrdenMeritoJson(String codigoPuesto, Long idEvaluacion) {
        OrdenMeritoDTO datos = construirDatosOrdenMerito(codigoPuesto, idEvaluacion);
        ReporteAbst<OrdenMeritoDTO> reporte = new ReporteOrdenMerito<>(datos, new FormatoJsonImplementor());
        return reporte.emitir();
    }

    /**
     * Emisión vía Bridge en formato texto alineado para vista de impresión.
     */
    @Transactional(readOnly = true)
    public String emitirOrdenMeritoImpresion(String codigoPuesto, Long idEvaluacion) {
        OrdenMeritoDTO datos = construirDatosOrdenMerito(codigoPuesto, idEvaluacion);
        ReporteAbst<String> reporte = new ReporteOrdenMerito<>(datos, new FormatoImpresionImplementor());
        return reporte.emitir();
    }

    /**
     * Emisión vía Bridge en formato CSV descargable.
     */
    @Transactional(readOnly = true)
    public String emitirOrdenMeritoCsv(String codigoPuesto, Long idEvaluacion) {
        OrdenMeritoDTO datos = construirDatosOrdenMerito(codigoPuesto, idEvaluacion);
        ReporteAbst<String> reporte = new ReporteOrdenMerito<>(datos, new FormatoCsvImplementor());
        return reporte.emitir();
    }

    private OrdenMeritoDTO construirDatosOrdenMerito(String codigoPuesto, Long idEvaluacion) {
        PuestoDAO puestoDAO = daoFactory.crearPuestoDAO();
        EvaluacionDAO evaluacionDAO = daoFactory.crearEvaluacionDAO();
        CuestionarioDAO cuestionarioDAO = daoFactory.crearCuestionarioDAO();

        if (codigoPuesto == null || codigoPuesto.isBlank()) {
            throw new ReglaNegocioException("Debe seleccionar un puesto para emitir el orden de mérito.");
        }

        Puesto puesto = puestoDAO.buscarPorCodigo(codigoPuesto)
                .orElseThrow(() -> new ReglaNegocioException("El puesto seleccionado no existe."));

        List<Evaluacion> evaluacionesPuesto = evaluacionDAO.listarPorPuesto(puesto.getCodigo());
        if (evaluacionesPuesto.isEmpty()) {
            throw new ReglaNegocioException("El puesto " + puesto.getNombre() + " no posee evaluaciones registradas.");
        }

        String nombreFiltroEvaluacion = "TODAS";
        if (idEvaluacion != null) {
            Evaluacion evalSeleccionada = evaluacionDAO.buscarPorId(idEvaluacion)
                    .orElseThrow(() -> new ReglaNegocioException("La evaluación seleccionada no existe."));
            if (!evalSeleccionada.getPuesto().getCodigo().equalsIgnoreCase(puesto.getCodigo())) {
                throw new ReglaNegocioException("La evaluación seleccionada no pertenece al puesto " + puesto.getNombre() + ".");
            }
            nombreFiltroEvaluacion = evalSeleccionada.getNombre();
        }

        List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorPuestoYEvaluacion(puesto.getCodigo(), idEvaluacion);
        if (cuestionarios.isEmpty()) {
            throw new ReglaNegocioException("No existen candidatos evaluados para los filtros seleccionados.");
        }

        Map<Long, Double> minimosPorCompetencia = puesto.getCompetenciasRequeridas().stream()
                .collect(Collectors.toMap(
                        cr -> cr.getCompetencia().getId(),
                        CompetenciaRequerida::getPuntajeMinimo,
                        (a, b) -> a
                ));

        List<CandidatoOrdenMeritoDTO> calificados = new ArrayList<>();
        Map<String, List<CandidatoOrdenMeritoDTO>> otrosEstados = new LinkedHashMap<>();

        for (Cuestionario c : cuestionarios) {
            Candidato cand = c.getCandidato();
            String estado = (c.getEstado() != null) ? c.getEstado().trim().toUpperCase() : "SIN_CONTESTAR";
            Resultado res = c.getResultado();

            boolean esCompletado = "COMPLETADO".equals(estado) && res != null && Boolean.TRUE.equals(res.getActivo());
            List<DetalleCompetenciaMeritoDTO> detalles = new ArrayList<>();

            if (esCompletado && res.getDetallesCompetencia() != null) {
                for (ResultadoCompetencia rc : res.getDetallesCompetencia()) {
                    Long idComp = rc.getCompetencia().getId();
                    Double minimo = minimosPorCompetencia.getOrDefault(idComp, 0.0);
                    detalles.add(DetalleCompetenciaMeritoDTO.builder()
                            .idCompetencia(idComp)
                            .nombreCompetencia(rc.getCompetencia().getNombre())
                            .puntajeObtenido(rc.getPuntajeObtenido())
                            .puntajeMinimo(minimo)
                            .cumpleMinimo(rc.getCumpleMinimo())
                            .build());
                }
                detalles.sort(Comparator.comparing(DetalleCompetenciaMeritoDTO::getNombreCompetencia));
            }

            CandidatoOrdenMeritoDTO itemDTO = CandidatoOrdenMeritoDTO.builder()
                    .nroCandidato(cand.getNroCandidato())
                    .apellido(cand.getApellido())
                    .nombre(cand.getNombre())
                    .tipoDocumento(cand.getTipoDocumento())
                    .nroDocumento(cand.getNroDocumento())
                    .nombreEvaluacion(c.getEvaluacion().getNombre())
                    .estadoCuestionario(estado)
                    .cumpleMinimos(esCompletado ? res.getCumplimiento() : false)
                    .puntajeTotal(esCompletado ? res.getPuntajeTotal() : null)
                    .ultimoIngreso(c.getUltimoIngreso())
                    .fechaCambioEstado(c.getFechaCambioEstado())
                    .cantAccesos(c.getCantAccesos())
                    .detallesCompetencia(detalles)
                    .build();

            if (esCompletado && Boolean.TRUE.equals(res.getCumplimiento())) {
                calificados.add(itemDTO);
            } else if (esCompletado) {
                otrosEstados.computeIfAbsent("NO_CALIFICA", k -> new ArrayList<>()).add(itemDTO);
            } else {
                otrosEstados.computeIfAbsent(estado, k -> new ArrayList<>()).add(itemDTO);
            }
        }

        // Ordenar calificados por puntaje descendente y luego alfabéticamente
        calificados.sort(Comparator
                .comparing(CandidatoOrdenMeritoDTO::getPuntajeTotal, Comparator.reverseOrder())
                .thenComparing(CandidatoOrdenMeritoDTO::getApellido)
                .thenComparing(CandidatoOrdenMeritoDTO::getNombre));

        for (int i = 0; i < calificados.size(); i++) {
            calificados.get(i).setPosicion(i + 1);
        }

        // Ordenar cada grupo de otros estados
        otrosEstados.forEach((clave, lista) -> {
            if ("NO_CALIFICA".equals(clave)) {
                lista.sort(Comparator
                        .comparing(CandidatoOrdenMeritoDTO::getPuntajeTotal, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(CandidatoOrdenMeritoDTO::getApellido)
                        .thenComparing(CandidatoOrdenMeritoDTO::getNombre));
            } else {
                lista.sort(Comparator
                        .comparing(CandidatoOrdenMeritoDTO::getApellido)
                        .thenComparing(CandidatoOrdenMeritoDTO::getNombre));
            }
        });

        return OrdenMeritoDTO.builder()
                .codigoPuesto(puesto.getCodigo())
                .nombrePuesto(puesto.getNombre())
                .nombreEmpresa(puesto.getEmpresa() != null ? puesto.getEmpresa().getNombre() : "")
                .filtroEvaluacion(nombreFiltroEvaluacion)
                .fechaGeneracion(LocalDateTime.now())
                .ordenMerito(calificados)
                .otrosEstados(otrosEstados)
                .build();
    }
}