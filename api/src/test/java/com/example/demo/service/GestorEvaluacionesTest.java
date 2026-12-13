package com.example.demo.service;

import com.example.demo.dao.*;
import com.example.demo.dto.*;
import com.example.demo.model.*;
import com.example.demo.state.EstadoActivo;
import com.example.demo.state.EstadoCompletado;
import com.example.demo.state.EstadoEnCurso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorEvaluacionesTest {

    @Mock private DAOFactory daoFactory;
    @Mock private CandidatoDAO candidatoDAO;
    @Mock private PuestoDAO puestoDAO;
    @Mock private FactorDAO factorDAO;
    @Mock private PreguntaDAO preguntaDAO;
    @Mock private CuestionarioDAO cuestionarioDAO;
    @Mock private EvaluacionDAO evaluacionDAO;
    @Mock private ConsultorDAO consultorDAO;

    private GestorEvaluaciones gestorEvaluaciones;

    @BeforeEach
    void setUp() {
        when(daoFactory.crearCandidatoDAO()).thenReturn(candidatoDAO);
        when(daoFactory.crearPuestoDAO()).thenReturn(puestoDAO);
        when(daoFactory.crearFactorDAO()).thenReturn(factorDAO);
        when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
        when(daoFactory.crearCuestionarioDAO()).thenReturn(cuestionarioDAO);
        when(daoFactory.crearEvaluacionDAO()).thenReturn(evaluacionDAO);
        when(daoFactory.crearConsultorDAO()).thenReturn(consultorDAO);

        gestorEvaluaciones = new GestorEvaluaciones(daoFactory);
    }

    @Test
    void validarCandidatos_detectaBloqueoPorEstadoActivoOEnCurso_flujo6A() {
        Candidato c1 = Candidato.builder().nroCandidato(1001L).apellido("GOMEZ").nombre("LAUTARO")
                .tipoDocumento("DNI").nroDocumento("44123456").fechaNacimiento(LocalDate.of(2002, 5, 14)).build();
        Candidato c2 = Candidato.builder().nroCandidato(1002L).apellido("PEREZ").nombre("CAMILA")
                .tipoDocumento("DNI").nroDocumento("45111222").fechaNacimiento(LocalDate.of(2003, 8, 30)).build();

        Cuestionario cuestActivo = Cuestionario.builder().id(1L).candidato(c1).estado("ACTIVO").build();
        cuestActivo.cambiarEstado(new EstadoActivo());

        Cuestionario cuestCompletado = Cuestionario.builder().id(2L).candidato(c2).estado("COMPLETADO").build();
        cuestCompletado.cambiarEstado(new EstadoCompletado());

        when(candidatoDAO.buscarPorNumeros(List.of(1001L, 1002L))).thenReturn(List.of(c1, c2));
        when(cuestionarioDAO.buscarPorCandidatos(List.of(1001L, 1002L))).thenReturn(List.of(cuestActivo, cuestCompletado));

        ValidacionCandidatosDTO res = gestorEvaluaciones.validarCandidatos(List.of(1001L, 1002L));

        assertFalse(res.isValido());
        assertEquals(1, res.getCandidatosBloqueados().size());
        assertEquals(1001L, res.getCandidatosBloqueados().get(0).getNroCandidato());
        assertEquals("ACTIVO", res.getCandidatosBloqueados().get(0).getEstadoCuestionario());
    }

    @Test
    void validarPuesto_detectaCompetenciaNoEvaluableConMenosDeDosPreguntas_flujo8A() {
        Competencia comp = Competencia.builder().id(10L).codigo("COMP-01").nombre("LEALTAD").activo(true).build();
        Factor factor = Factor.builder().id(100L).nombre("CREDIBILIDAD").activo(true).competencia(comp).build();
        Puesto puesto = Puesto.builder()
                .codigo("PM-01")
                .nombre("LIDER TIC")
                .activo(true)
                .competenciasRequeridas(List.of(
                        CompetenciaRequerida.builder().competencia(comp).puntajeMinimo(7.5).build()
                ))
                .build();

        when(puestoDAO.buscarPorCodigo("PM-01")).thenReturn(Optional.of(puesto));
        when(factorDAO.obtenerFactoresPorCompetencia(10L)).thenReturn(List.of(factor));
        when(preguntaDAO.contarPreguntasActivasPorFactor(100L)).thenReturn(1L); // Menos de 2

        ValidacionPuestoDTO res = gestorEvaluaciones.validarPuestoParaEvaluacion("PM-01");

        assertFalse(res.isEvaluable());
        assertEquals(1, res.getCompetenciasNoEvaluables().size());
        assertEquals("LEALTAD", res.getCompetenciasNoEvaluables().get(0).getNombreCompetencia());
    }

    @Test
    void evaluarCandidatos_creaEvaluacionYCuestionariosEnEstadoActivo() {
        Candidato c1 = Candidato.builder().nroCandidato(1001L).apellido("GOMEZ").nombre("LAUTARO")
                .tipoDocumento("DNI").nroDocumento("44123456").fechaNacimiento(LocalDate.of(2002, 5, 14)).build();

        Competencia comp = Competencia.builder().id(10L).codigo("COMP-01").nombre("LEALTAD").activo(true).build();
        Factor factor = Factor.builder().id(100L).nombre("CREDIBILIDAD").activo(true).competencia(comp).build();
        Empresa empresa = Empresa.builder().id(1L).nombre("GLOBANT").build();
        Puesto puesto = Puesto.builder()
                .codigo("PM-01").nombre("LIDER TIC").activo(true).empresa(empresa)
                .competenciasRequeridas(List.of(CompetenciaRequerida.builder().competencia(comp).puntajeMinimo(7.5).build()))
                .build();
        Consultor consultor = Consultor.builder().id(1L).nombreUsuario("ADMIN").build();

        when(candidatoDAO.buscarPorNumeros(List.of(1001L))).thenReturn(List.of(c1));
        when(cuestionarioDAO.buscarPorCandidatos(List.of(1001L))).thenReturn(List.of());
        when(puestoDAO.buscarPorCodigo("PM-01")).thenReturn(Optional.of(puesto));
        when(factorDAO.obtenerFactoresPorCompetencia(10L)).thenReturn(List.of(factor));
        when(preguntaDAO.contarPreguntasActivasPorFactor(100L)).thenReturn(2L);
        when(consultorDAO.obtenerConsultorPorDefecto()).thenReturn(Optional.of(consultor));
        when(evaluacionDAO.guardar(any())).thenAnswer(inv -> {
            Evaluacion e = inv.getArgument(0);
            e.setId(50L);
            return e;
        });
        when(cuestionarioDAO.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        EvaluarCandidatosRequestDTO req = EvaluarCandidatosRequestDTO.builder()
                .codigoPuesto("PM-01")
                .candidatos(List.of(CandidatoClaveDTO.builder().nroCandidato(1001L).claveIngreso("ABCD1234").build()))
                .build();

        EvaluacionCreadaDTO creada = gestorEvaluaciones.evaluarCandidatos(req);

        assertEquals(50L, creada.getIdEvaluacion());
        assertEquals(1, creada.getCandidatos().size());
        assertEquals("ACTIVO", creada.getCandidatos().get(0).getEstado());

        ArgumentCaptor<Cuestionario> captor = ArgumentCaptor.forClass(Cuestionario.class);
        verify(cuestionarioDAO).guardar(captor.capture());
        assertTrue(captor.getValue().bloqueaNuevaEvaluacion());
        assertEquals("ABCD1234", captor.getValue().getClaveIngreso());
    }

    @Test
    void exportarNomina_generaExcelYCsvMedianteStrategy() {
        Empresa empresa = Empresa.builder().id(1L).nombre("GLOBANT").build();
        Puesto puesto = Puesto.builder().codigo("PM-01").nombre("LIDER TIC").empresa(empresa).build();
        Evaluacion eval = Evaluacion.builder().id(50L).nombre("TANDA 1").fechaCreacion(LocalDateTime.now()).puesto(puesto).build();
        Candidato cand = Candidato.builder().nroCandidato(1001L).apellido("GOMEZ").nombre("LAUTARO")
                .tipoDocumento("DNI").nroDocumento("44123456").build();
        Cuestionario cuest = Cuestionario.builder().id(1L).evaluacion(eval).candidato(cand)
                .claveIngreso("ABCD1234").estado("ACTIVO").build();

        when(evaluacionDAO.buscarPorId(50L)).thenReturn(Optional.of(eval));
        when(cuestionarioDAO.buscarPorPuestoYEvaluacion("PM-01", 50L)).thenReturn(List.of(cuest));

        GestorEvaluaciones.ArchivoExportado excel = gestorEvaluaciones.exportNominaEvaluacion(50L, "EXCEL");
        assertTrue(excel.contenido().length > 0);
        assertEquals("nomina_evaluacion_50.xlsx", excel.nombreArchivo());

        GestorEvaluaciones.ArchivoExportado csv = gestorEvaluaciones.exportNominaEvaluacion(50L, "CSV");
        assertTrue(new String(csv.contenido()).contains("ABCD1234"));
        assertEquals("nomina_evaluacion_50.csv", csv.nombreArchivo());
    }
}
