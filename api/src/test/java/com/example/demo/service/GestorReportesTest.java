package com.example.demo.service;

import com.example.demo.dao.CuestionarioDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.EvaluacionDAO;
import com.example.demo.dao.PuestoDAO;
import com.example.demo.dto.OrdenMeritoDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorReportesTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private EvaluacionDAO evaluacionDAO;

    @Mock
    private CuestionarioDAO cuestionarioDAO;

    @InjectMocks
    private GestorReportes gestorReportes;

    private Puesto puesto;
    private Evaluacion evaluacion;
    private Competencia compJava;

    @BeforeEach
    void setUp() {
        lenient().when(daoFactory.crearPuestoDAO()).thenReturn(puestoDAO);
        lenient().when(daoFactory.crearEvaluacionDAO()).thenReturn(evaluacionDAO);
        lenient().when(daoFactory.crearCuestionarioDAO()).thenReturn(cuestionarioDAO);

        Empresa emp = Empresa.builder().id(1L).nombre("MERCADO LIBRE").build();
        compJava = Competencia.builder().id(1L).nombre("JAVA").activo(true).build();

        puesto = Puesto.builder()
                .codigo("DEV-SR-01")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .empresa(emp)
                .competenciasRequeridas(List.of(
                        CompetenciaRequerida.builder().competencia(compJava).puntajeMinimo(7.0).build()
                ))
                .build();

        evaluacion = Evaluacion.builder()
                .id(1L)
                .nombre("TANDA 1")
                .fechaCreacion(LocalDateTime.now())
                .puesto(puesto)
                .build();
    }

    @Test
    void emitirOrdenMeritoJson_clasificaOrdenaYAgrupaCorrectamente() {
        Candidato c1 = Candidato.builder().nroCandidato(1L).apellido("GOMEZ").nombre("JUAN").tipoDocumento("DNI").nroDocumento("111").fechaNacimiento(LocalDate.of(2000, 1, 1)).build();
        Candidato c2 = Candidato.builder().nroCandidato(2L).apellido("PEREZ").nombre("ANA").tipoDocumento("DNI").nroDocumento("222").fechaNacimiento(LocalDate.of(2000, 1, 1)).build();
        Candidato c3 = Candidato.builder().nroCandidato(3L).apellido("LOPEZ").nombre("LUIS").tipoDocumento("DNI").nroDocumento("333").fechaNacimiento(LocalDate.of(2000, 1, 1)).build();
        Candidato c4 = Candidato.builder().nroCandidato(4L).apellido("DIAZ").nombre("SOL").tipoDocumento("DNI").nroDocumento("444").fechaNacimiento(LocalDate.of(2000, 1, 1)).build();

        Resultado r1 = Resultado.builder().activo(true).cumplimiento(true).puntajeTotal(8.0)
                .detallesCompetencia(List.of(ResultadoCompetencia.builder().competencia(compJava).puntajeObtenido(8.0).cumpleMinimo(true).build()))
                .build();
        Resultado r2 = Resultado.builder().activo(true).cumplimiento(true).puntajeTotal(9.5)
                .detallesCompetencia(List.of(ResultadoCompetencia.builder().competencia(compJava).puntajeObtenido(9.5).cumpleMinimo(true).build()))
                .build();
        Resultado r3 = Resultado.builder().activo(true).cumplimiento(false).puntajeTotal(6.0)
                .detallesCompetencia(List.of(ResultadoCompetencia.builder().competencia(compJava).puntajeObtenido(6.0).cumpleMinimo(false).build()))
                .build();

        Cuestionario q1 = Cuestionario.builder().id(1L).estado("COMPLETADO").evaluacion(evaluacion).candidato(c1).resultado(r1).cantAccesos(1).fechaCambioEstado(LocalDateTime.now()).build();
        Cuestionario q2 = Cuestionario.builder().id(2L).estado("COMPLETADO").evaluacion(evaluacion).candidato(c2).resultado(r2).cantAccesos(1).fechaCambioEstado(LocalDateTime.now()).build();
        Cuestionario q3 = Cuestionario.builder().id(3L).estado("COMPLETADO").evaluacion(evaluacion).candidato(c3).resultado(r3).cantAccesos(1).fechaCambioEstado(LocalDateTime.now()).build();
        Cuestionario q4 = Cuestionario.builder().id(4L).estado("INCOMPLETO").evaluacion(evaluacion).candidato(c4).resultado(null).cantAccesos(2).fechaCambioEstado(LocalDateTime.now()).build();

        when(puestoDAO.buscarPorCodigo("DEV-SR-01")).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.listarPorPuesto("DEV-SR-01")).thenReturn(List.of(evaluacion));
        when(cuestionarioDAO.buscarPorPuestoYEvaluacion("DEV-SR-01", null)).thenReturn(List.of(q1, q2, q3, q4));

        OrdenMeritoDTO reporte = gestorReportes.emitirOrdenMeritoJson("DEV-SR-01", null);

        // 1° Ana Perez (9.5), 2° Juan Gomez (8.0)
        assertEquals(2, reporte.getOrdenMerito().size());
        assertEquals(1, reporte.getOrdenMerito().get(0).getPosicion());
        assertEquals("PEREZ", reporte.getOrdenMerito().get(0).getApellido());
        assertEquals(2, reporte.getOrdenMerito().get(1).getPosicion());
        assertEquals("GOMEZ", reporte.getOrdenMerito().get(1).getApellido());

        // No califica (Luis Lopez) e Incompleto (Sol Diaz sin puntaje)
        assertEquals(1, reporte.getOtrosEstados().get("NO_CALIFICA").size());
        assertEquals(1, reporte.getOtrosEstados().get("INCOMPLETO").size());
        assertNull(reporte.getOtrosEstados().get("INCOMPLETO").get(0).getPuntajeTotal());
    }

    @Test
    void emitirOrdenMerito_formatosBridgeImpresionYCsv() {
        Candidato c1 = Candidato.builder().nroCandidato(1L).apellido("GOMEZ").nombre("JUAN").tipoDocumento("DNI").nroDocumento("111").fechaNacimiento(LocalDate.of(2000, 1, 1)).build();
        Resultado r1 = Resultado.builder().activo(true).cumplimiento(true).puntajeTotal(8.5).detallesCompetencia(List.of()).build();
        Cuestionario q1 = Cuestionario.builder().id(1L).estado("COMPLETADO").evaluacion(evaluacion).candidato(c1).resultado(r1).cantAccesos(1).fechaCambioEstado(LocalDateTime.now()).build();

        when(puestoDAO.buscarPorCodigo("DEV-SR-01")).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.listarPorPuesto("DEV-SR-01")).thenReturn(List.of(evaluacion));
        when(cuestionarioDAO.buscarPorPuestoYEvaluacion("DEV-SR-01", null)).thenReturn(List.of(q1));

        String textoImpresion = gestorReportes.emitirOrdenMeritoImpresion("DEV-SR-01", null);
        String csv = gestorReportes.emitirOrdenMeritoCsv("DEV-SR-01", null);

        assertTrue(textoImpresion.contains("ORDEN DE MERITO"));
        assertTrue(textoImpresion.contains("GOMEZ, JUAN"));
        assertTrue(csv.contains("ORDEN_DE_MERITO;1;1;GOMEZ;JUAN"));
    }

    @Test
    void emitirOrdenMerito_puestoSinEvaluaciones_lanzaExcepcion() {
        when(puestoDAO.buscarPorCodigo("ARQ-JR-03")).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.listarPorPuesto("DEV-SR-01")).thenReturn(List.of());

        assertThrows(ReglaNegocioException.class,
                () -> gestorReportes.emitirOrdenMeritoJson("ARQ-JR-03", null));
    }
}