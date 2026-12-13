package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.FactorDAO;
import com.example.demo.dao.OpcionRespuestaDAO;
import com.example.demo.dao.PreguntaDAO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.Factor;
import com.example.demo.model.ItemConjunto;
import com.example.demo.model.OpcionRespuesta;
import com.example.demo.model.Pregunta;
import com.example.demo.model.TipoPregunta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {

    private static final Long ID_COMPETENCIA = 1L;
    private static final Long ID_FACTOR = 2L;
    private static final Long ID_CONJUNTO = 3L;

    @Mock
    private DAOFactory daoFactory;
    @Mock
    private PreguntaDAO preguntaDAO;
    @Mock
    private CompetenciaDAO competenciaDAO;
    @Mock
    private FactorDAO factorDAO;
    @Mock
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @InjectMocks
    private GestorPreguntas gestor;

    private Competencia competenciaReal;
    private Factor factorReal;
    private ConjuntoOpciones conjuntoReal;

    @BeforeEach
    void setUp() {
        lenient().when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
        lenient().when(daoFactory.crearCompetenciaDAO()).thenReturn(competenciaDAO);
        lenient().when(daoFactory.crearFactorDAO()).thenReturn(factorDAO);
        lenient().when(daoFactory.crearOpcionRespuestaDAO()).thenReturn(opcionRespuestaDAO);

        competenciaReal = Competencia.builder().id(ID_COMPETENCIA).nombre("LIDERAZGO").activo(true).build();
        factorReal = Factor.builder().id(ID_FACTOR).nombre("DELEGACIÓN").activo(true).competencia(competenciaReal).build();
        conjuntoReal = ConjuntoOpciones.builder().id(ID_CONJUNTO).nombre("FRECUENCIA").activo(true).build();
        conjuntoReal.agregarItem(item(2, "A VECES"));
        conjuntoReal.agregarItem(item(1, "NUNCA"));
        conjuntoReal.agregarItem(item(3, "SIEMPRE"));

        lenient().when(competenciaDAO.buscarPorId(ID_COMPETENCIA)).thenReturn(Optional.of(competenciaReal));
        lenient().when(factorDAO.obtenerPorId(ID_FACTOR)).thenReturn(Optional.of(factorReal));
        lenient().when(opcionRespuestaDAO.obtenerPorId(ID_CONJUNTO)).thenReturn(Optional.of(conjuntoReal));
    }

    // ---------------------------------------------------------------- alta correcta

    @Test
    void darDeAltaPregunta_DatosValidos_PersisteNormalizadaConOpcionesOrdenadas() {
        Pregunta creada = alta("  nombre uno ", "  ¿delega tareas?  ", "  detalle ",
                opciones(3, 2.0, 1, 3.0, 2, 5.0), TipoPregunta.ESCALA);

        ArgumentCaptor<Pregunta> captor = ArgumentCaptor.forClass(Pregunta.class);
        verify(preguntaDAO).crearPregunta(captor.capture());
        Pregunta p = captor.getValue();
        assertSame(creada, p);
        assertEquals("NOMBRE UNO", p.getNombre());
        assertEquals("¿DELEGA TAREAS?", p.getEnunciado());
        assertEquals("DETALLE", p.getDescripcion());
        assertEquals(TipoPregunta.ESCALA, p.getTipo());
        assertTrue(p.getActivo());
        assertSame(factorReal, p.getFactor());
        assertSame(conjuntoReal, p.getConjuntoOpciones());

        assertEquals(List.of(1, 2, 3), p.getOpciones().stream().map(OpcionRespuesta::getOrden).toList());
        assertEquals(List.of("NUNCA", "A VECES", "SIEMPRE"), p.getOpciones().stream().map(OpcionRespuesta::getTexto).toList());
        assertEquals(List.of(3.0, 5.0, 2.0), p.getOpciones().stream().map(OpcionRespuesta::getPuntaje).toList());
        p.getOpciones().forEach(o -> {
            assertSame(p, o.getPregunta());
            assertTrue(o.getActivo());
            assertNull(o.getId());
        });
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void darDeAltaPregunta_DescripcionVacia_SeGuardaNull(String descripcion) {
        Pregunta p = alta("n", "e", descripcion, opcionesValidas(), null);
        assertNull(p.getDescripcion());
    }

    @Test
    void darDeAltaPregunta_TipoNull_UsaOpcionMultiple() {
        assertEquals(TipoPregunta.OPCION_MULTIPLE, alta("n", "e", null, opcionesValidas(), null).getTipo());
    }

    @ParameterizedTest
    @EnumSource(TipoPregunta.class)
    void darDeAltaPregunta_TipoExplicito_SeRespeta(TipoPregunta tipo) {
        assertEquals(tipo, alta("n", "e", null, opcionesValidas(), tipo).getTipo());
    }

    // ---------------------------------------------------------------- etapa 1: omisiones

    @Test
    void darDeAltaPregunta_TodoVacio_InformaLasCincoOmisiones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                gestor.darDeAltaPregunta(null, null, "  ", "", null, null, null, null));
        assertEquals(List.of(
                "El campo Competencia es obligatorio.",
                "El campo Factor es obligatorio.",
                "El campo Nombre de Pregunta es obligatorio.",
                "El campo Pregunta es obligatorio.",
                "El campo Opción de Respuesta es obligatorio."), ex.getErrores());
        verify(preguntaDAO, never()).crearPregunta(any());
    }

    @Test
    void darDeAltaPregunta_ReferenciasSinId_InformaLasTresOmisiones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                gestor.darDeAltaPregunta(Competencia.builder().build(), Factor.builder().build(), "n", "e", null,
                        opcionesValidas(), null, ConjuntoOpciones.builder().build()));
        assertEquals(3, ex.getErrores().size());
        assertTrue(ex.getErrores().contains("El campo Competencia es obligatorio."));
        assertTrue(ex.getErrores().contains("El campo Factor es obligatorio."));
        assertTrue(ex.getErrores().contains("El campo Opción de Respuesta es obligatorio."));
    }

    @Test
    void darDeAltaPregunta_ConjuntoYPonderacionesNull_InformaPonderacionesSinCargar() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, null));
        assertEquals(List.of("Debe cargar las ponderaciones de las opciones de respuesta."), ex.getErrores());
    }

    @Test
    void darDeAltaPregunta_ConjuntoYPonderacionesVacias_InformaPonderacionesSinCargar() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, new ArrayList<>()));
        assertEquals(List.of("Debe cargar las ponderaciones de las opciones de respuesta."), ex.getErrores());
    }

    @Test
    void darDeAltaPregunta_PonderacionNull_InformaOrdenYPuntajeDeEsaPosicion() {
        List<OpcionRespuesta> ops = new ArrayList<>(Arrays.asList(op(1, 5.0), null, op(3, 5.0)));
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, ops));
        assertEquals(List.of("La ponderación 2 no tiene orden de opción.", "La ponderación 2 no tiene puntaje."), ex.getErrores());
    }

    @Test
    void darDeAltaPregunta_PonderacionSinOrdenNiPuntaje_InformaCadaFaltante() {
        List<OpcionRespuesta> ops = List.of(op(null, 5.0), op(2, null), op(3, 5.0));
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, ops));
        assertEquals(List.of("La ponderación 1 no tiene orden de opción.", "La ponderación 2 no tiene puntaje."), ex.getErrores());
    }

    // ---------------------------------------------------------------- etapa 2: largos

    @Test
    void darDeAltaPregunta_TresCamposExcedidos_InformaLosTresJuntos() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                invocar("a".repeat(151), "b".repeat(1001), "c".repeat(501), opcionesValidas()));
        assertEquals(3, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("Nombre de Pregunta") && ex.getErrores().get(0).contains("150"));
        assertTrue(ex.getErrores().get(1).contains("Pregunta") && ex.getErrores().get(1).contains("1000"));
        assertTrue(ex.getErrores().get(2).contains("Descripción") && ex.getErrores().get(2).contains("500"));
    }

    @Test
    void darDeAltaPregunta_JustoEnElLimite_Pasa() {
        Pregunta p = alta(" " + "a".repeat(150) + " ", "b".repeat(1000), "c".repeat(500), opcionesValidas(), null);
        assertEquals(150, p.getNombre().length());
        assertEquals(1000, p.getEnunciado().length());
        assertEquals(500, p.getDescripcion().length());
    }

    @Test
    void darDeAltaPregunta_UnSoloCampoExcedido_InformaSoloEse() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                invocar("n", "b".repeat(1001), null, opcionesValidas()));
        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("1000"));
    }

    // ---------------------------------------------------------------- etapa 3: referencias

    @Test
    void darDeAltaPregunta_ReferenciasInexistentes_InformaLasTresJuntas() {
        when(competenciaDAO.buscarPorId(ID_COMPETENCIA)).thenReturn(Optional.empty());
        when(factorDAO.obtenerPorId(ID_FACTOR)).thenReturn(Optional.empty());
        when(opcionRespuestaDAO.obtenerPorId(ID_CONJUNTO)).thenReturn(Optional.empty());

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, opcionesValidas()));
        assertEquals(List.of(
                "La competencia seleccionada no existe.",
                "El factor seleccionado no existe.",
                "La opción de respuesta seleccionada no existe."), ex.getErrores());
    }

    @Test
    void darDeAltaPregunta_CompetenciaDeBaja_InformaSoloLaCompetencia() {
        competenciaReal.setActivo(false);
        assertEquals(List.of("La competencia seleccionada no existe."), erroresDeAlta());
    }

    @Test
    void darDeAltaPregunta_FactorDeBaja_InformaSoloElFactor() {
        factorReal.setActivo(false);
        assertEquals(List.of("El factor seleccionado no existe."), erroresDeAlta());
    }

    @Test
    void darDeAltaPregunta_ConjuntoDeBaja_InformaSoloElConjunto() {
        conjuntoReal.setActivo(false);
        assertEquals(List.of("La opción de respuesta seleccionada no existe."), erroresDeAlta());
    }

    @Test
    void darDeAltaPregunta_FactorDeOtraCompetencia_Falla() {
        factorReal.setCompetencia(Competencia.builder().id(99L).activo(true).build());
        assertEquals(List.of("El factor seleccionado no pertenece a la competencia seleccionada."), erroresDeAlta());
    }

    // ---------------------------------------------------------------- etapa 4: ponderaciones

    @Test
    void darDeAltaPregunta_PonderacionFaltante_InformaElOrdenFaltante() {
        assertEquals(List.of("Faltan ponderaciones para las opciones: [3]."),
                erroresDeAlta(opciones(1, 5.0, 2, 5.0)));
    }

    @Test
    void darDeAltaPregunta_PonderacionSobrante_InformaElOrdenSobrante() {
        assertEquals(List.of("Hay ponderaciones para opciones que no pertenecen al conjunto: [4]."),
                erroresDeAlta(opciones(1, 2.0, 2, 2.0, 3, 2.0, 4, 4.0)));
    }

    @Test
    void darDeAltaPregunta_PonderacionRepetida_InformaRepetidaYFaltante() {
        assertEquals(List.of(
                "Hay ponderaciones repetidas para las opciones: [2].",
                "Faltan ponderaciones para las opciones: [3]."),
                erroresDeAlta(opciones(1, 5.0, 2, 2.5, 2, 2.5)));
    }

    @Test
    void darDeAltaPregunta_PuntajeNegativo_InformaLaOpcion() {
        assertEquals(List.of("El puntaje de la opción 1 debe ser un número mayor o igual a 0."),
                erroresDeAlta(opciones(1, -1.0, 2, 5.0, 3, 6.0)));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void darDeAltaPregunta_PuntajeNoFinito_Falla(double puntaje) {
        assertEquals(List.of("El puntaje de la opción 2 debe ser un número mayor o igual a 0."),
                erroresDeAlta(opciones(1, 5.0, 2, puntaje, 3, 5.0)));
    }

    @Test
    void darDeAltaPregunta_SumaNueve_InformaCuantoSuman() {
        assertEquals(List.of("Los puntajes deben sumar 10 y actualmente suman 9."),
                erroresDeAlta(opciones(1, 3.0, 2, 3.0, 3, 3.0)));
    }

    @Test
    void darDeAltaPregunta_SumaConErrorDeRedondeo_InformaSumaLegible() {
        assertEquals(List.of("Los puntajes deben sumar 10 y actualmente suman 9.9."),
                erroresDeAlta(opciones(1, 3.3, 2, 3.3, 3, 3.3)));
    }

    @Test
    void darDeAltaPregunta_UnaOpcionConTodoElPuntaje_EsValida() {
        List<OpcionRespuesta> ops = opciones(1, 10.0, 2, 0.0, 3, 0.0);
        assertNotNull(alta("n", "e", null, ops, null));
    }

    @Test
    void darDeAltaPregunta_SumaDecimalExacta_EsValida() {
        assertNotNull(alta("n", "e", null, opciones(1, 3.3, 2, 3.3, 3, 3.4), null));
    }

    @Test
    void darDeAltaPregunta_SumaDentroDeTolerancia_Pasa() {
        assertNotNull(alta("n", "e", null, opciones(1, 4.99995, 2, 5.0, 3, 0.0), null));
    }

    @Test
    void darDeAltaPregunta_SumaFueraDeTolerancia_Falla() {
        assertEquals(List.of("Los puntajes deben sumar 10 y actualmente suman 9.9998."),
                erroresDeAlta(opciones(1, 4.9998, 2, 5.0, 3, 0.0)));
    }

    // ---------------------------------------------------------------- etapa 5: existencia

    @Test
    void darDeAltaPregunta_NombreRepetido_InformaSoloElNombre() {
        when(preguntaDAO.existePorNombreEnFactor(ID_FACTOR, "N")).thenReturn(true);
        List<String> errores = erroresDeAlta();
        assertEquals(1, errores.size());
        assertTrue(errores.get(0).contains("nombre de pregunta 'N' ya existe"));
    }

    @Test
    void darDeAltaPregunta_EnunciadoRepetido_InformaSoloElEnunciado() {
        when(preguntaDAO.existePorEnunciadoEnFactor(ID_FACTOR, "E")).thenReturn(true);
        List<String> errores = erroresDeAlta();
        assertEquals(1, errores.size());
        assertTrue(errores.get(0).contains("enunciado"));
    }

    @Test
    void darDeAltaPregunta_NombreYEnunciadoRepetidos_InformaAmbos() {
        when(preguntaDAO.existePorNombreEnFactor(ID_FACTOR, "N")).thenReturn(true);
        when(preguntaDAO.existePorEnunciadoEnFactor(ID_FACTOR, "E")).thenReturn(true);
        List<String> errores = erroresDeAlta();
        assertEquals(2, errores.size());
        assertTrue(errores.get(0).contains("nombre"));
        assertTrue(errores.get(1).contains("enunciado"));
    }

    @Test
    void darDeAltaPregunta_ConsultaExistencia_UsaTextoNormalizado() {
        alta("  nombre x ", "  enunciado y ", null, opcionesValidas(), null);
        verify(preguntaDAO).existePorNombreEnFactor(ID_FACTOR, "NOMBRE X");
        verify(preguntaDAO).existePorEnunciadoEnFactor(ID_FACTOR, "ENUNCIADO Y");
    }

    @Test
    void darDeAltaPregunta_ExisteEnOtroFactor_SePermite() {
        lenient().when(preguntaDAO.existePorNombreEnFactor(99L, "N")).thenReturn(true);
        lenient().when(preguntaDAO.existePorEnunciadoEnFactor(99L, "E")).thenReturn(true);
        assertNotNull(alta("n", "e", null, opcionesValidas(), null));
        verify(preguntaDAO).crearPregunta(any(Pregunta.class));
    }

    // ---------------------------------------------------------------- corte por etapas

    @Test
    void darDeAltaPregunta_OmisionYLargoExcedido_InformaSoloLaOmision() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                gestor.darDeAltaPregunta(null, refFactor(), "n", "b".repeat(1001), null, opcionesValidas(), null, refConjunto()));
        assertEquals(List.of("El campo Competencia es obligatorio."), ex.getErrores());
        verifyNoInteractions(competenciaDAO, factorDAO, opcionRespuestaDAO);
        verify(preguntaDAO, never()).crearPregunta(any());
    }

    @Test
    void darDeAltaPregunta_LargoExcedidoYReferenciaInexistente_InformaSoloElLargo() {
        lenient().when(competenciaDAO.buscarPorId(anyLong())).thenReturn(Optional.empty());
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                invocar("a".repeat(151), "e", null, opcionesValidas()));
        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("150"));
        verifyNoInteractions(competenciaDAO, factorDAO, opcionRespuestaDAO);
        verify(preguntaDAO, never()).crearPregunta(any());
    }

    @Test
    void darDeAltaPregunta_ReferenciaInexistenteYPonderacionInvalida_InformaSoloLaReferencia() {
        when(factorDAO.obtenerPorId(ID_FACTOR)).thenReturn(Optional.empty());
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                invocar("n", "e", null, opciones(1, 1.0)));
        assertEquals(List.of("El factor seleccionado no existe."), ex.getErrores());
        verify(preguntaDAO, never()).crearPregunta(any());
    }

    @Test
    void darDeAltaPregunta_PonderacionInvalidaYPreguntaExistente_InformaSoloLaPonderacion() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                invocar("n", "e", null, opcionesSuma9()));
        assertEquals(1, ex.getErrores().size());
        verify(preguntaDAO, never()).existePorNombreEnFactor(anyLong(), anyString());
        verify(preguntaDAO, never()).existePorEnunciadoEnFactor(anyLong(), anyString());
        verify(preguntaDAO, never()).crearPregunta(any());
    }

    // ---------------------------------------------------------------- buscarPregunta

    @Test
    void buscarPregunta_NombreConEspacios_LoRecortaYDevuelveLoDelDao() {
        List<Pregunta> esperado = List.of(Pregunta.builder().id(7L).build());
        when(preguntaDAO.buscarPregunta(competenciaReal, factorReal, "abc")).thenReturn(esperado);
        assertSame(esperado, gestor.buscarPregunta(competenciaReal, factorReal, "  abc "));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void buscarPregunta_NombreVacio_PasaNullAlDao(String nombre) {
        when(preguntaDAO.buscarPregunta(isNull(), isNull(), isNull())).thenReturn(List.of());
        assertTrue(gestor.buscarPregunta(null, null, nombre).isEmpty());
        verify(preguntaDAO).buscarPregunta(null, null, null);
    }

    // ---------------------------------------------------------------- obtenerFactoresPorCompetencia

    @Test
    void obtenerFactoresPorCompetencia_ConId_DevuelveLoDelDao() {
        List<Factor> esperado = List.of(factorReal);
        when(factorDAO.obtenerFactoresPorCompetencia(ID_COMPETENCIA)).thenReturn(esperado);
        assertSame(esperado, gestor.obtenerFactoresPorCompetencia(ID_COMPETENCIA));
    }

    @Test
    void obtenerFactoresPorCompetencia_SinResultados_DevuelveListaVacia() {
        when(factorDAO.obtenerFactoresPorCompetencia(50L)).thenReturn(List.of());
        assertTrue(gestor.obtenerFactoresPorCompetencia(50L).isEmpty());
    }

    @Test
    void obtenerFactoresPorCompetencia_IdNull_DevuelveVaciaSinConsultarAlDao() {
        assertTrue(gestor.obtenerFactoresPorCompetencia(null).isEmpty());
        verifyNoInteractions(factorDAO);
    }

    // ---------------------------------------------------------------- auxiliares

    private Pregunta invocar(String nombre, String enunciado, String descripcion, List<OpcionRespuesta> ops) {
        return gestor.darDeAltaPregunta(Competencia.builder().id(ID_COMPETENCIA).build(), refFactor(),
                nombre, enunciado, descripcion, ops, null, refConjunto());
    }

    private Pregunta alta(String nombre, String enunciado, String descripcion,
                          List<OpcionRespuesta> ops, TipoPregunta tipo) {
        return gestor.darDeAltaPregunta(Competencia.builder().id(ID_COMPETENCIA).build(), refFactor(),
                nombre, enunciado, descripcion, ops, tipo, refConjunto());
    }

    private List<String> erroresDeAlta() {
        return erroresDeAlta(opcionesValidas());
    }

    private List<String> erroresDeAlta(List<OpcionRespuesta> ops) {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> invocar("n", "e", null, ops));
        verify(preguntaDAO, never()).crearPregunta(any());
        return ex.getErrores();
    }

    private Factor refFactor() {
        return Factor.builder().id(ID_FACTOR).build();
    }

    private ConjuntoOpciones refConjunto() {
        return ConjuntoOpciones.builder().id(ID_CONJUNTO).build();
    }

    private ItemConjunto item(int orden, String descripcion) {
        return ItemConjunto.builder().orden(orden).descripcion(descripcion).build();
    }

    private OpcionRespuesta op(Integer orden, Double puntaje) {
        return OpcionRespuesta.builder().orden(orden).puntaje(puntaje).build();
    }

    /** Pares (orden, puntaje) alternados. */
    private List<OpcionRespuesta> opciones(Number... pares) {
        List<OpcionRespuesta> lista = new ArrayList<>();
        for (int i = 0; i < pares.length; i += 2) {
            lista.add(op(pares[i].intValue(), pares[i + 1].doubleValue()));
        }
        return lista;
    }

    private List<OpcionRespuesta> opcionesValidas() {
        return opciones(1, 2.0, 2, 3.0, 3, 5.0);
    }

    private List<OpcionRespuesta> opcionesSuma9() {
        return opciones(1, 3.0, 2, 3.0, 3, 3.0);
    }
}
