package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.FactorDAO;
import com.example.demo.dao.OpcionRespuestaDAO;
import com.example.demo.dao.PreguntaDAO;
import com.example.demo.dto.ModificarPreguntaRequestDTO;
import com.example.demo.dto.OpcionRespuestaDTO;
import com.example.demo.dto.PonderacionOpcionDTO;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {

    private static final Long ID_COMPETENCIA = 1L;
    private static final Long ID_FACTOR = 2L;
    private static final Long ID_CONJUNTO = 3L;

    @Mock private DAOFactory daoFactory;
    @Mock private PreguntaDAO preguntaDAO;
    @Mock private CompetenciaDAO competenciaDAO;
    @Mock private FactorDAO factorDAO;
    @Mock private OpcionRespuestaDAO opcionRespuestaDAO;
    @Mock private ServicioAuditoria servicioAuditoria;
    @InjectMocks private GestorPreguntas gestor;

    private final Competencia competencia = Competencia.builder().id(ID_COMPETENCIA).nombre("LIDERAZGO").build();
    private final Factor factor = Factor.builder().id(ID_FACTOR).nombre("DELEGACIÓN").competencia(competencia).build();
    private final ConjuntoOpciones conjunto = ConjuntoOpciones.builder().id(ID_CONJUNTO).nombre("FRECUENCIA").build();

    private void simularConsulta(Pregunta resultado) {
        when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
        when(preguntaDAO.obtenerPorId(4L)).thenReturn(Optional.ofNullable(resultado));
    }

    private ItemConjunto item(int orden, String descripcion) {
        return ItemConjunto.builder().orden(orden).descripcion(descripcion).build();
    }

    @Nested
    @DisplayName("CU 020 · Gestionar preguntas")
    class Busqueda {

        @Test
        void buscarPregunta_NombreConEspacios_LoRecortaYDevuelveLoDelDao() {
            List<Pregunta> esperado = List.of(Pregunta.builder().id(7L).build());
            when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
            when(preguntaDAO.buscarPregunta(competencia, factor, "abc")).thenReturn(esperado);
            assertSame(esperado, gestor.buscarPregunta(competencia, factor, "  abc "));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        void buscarPregunta_NombreVacio_PasaNullAlDao(String nombre) {
            when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
            when(preguntaDAO.buscarPregunta(isNull(), isNull(), isNull())).thenReturn(List.of());
            assertTrue(gestor.buscarPregunta(null, null, nombre).isEmpty());
            verify(preguntaDAO).buscarPregunta(null, null, null);
        }

        @ParameterizedTest
        @CsvSource({",,", "'','',''", "'   ',,'  '"})
        void buscarPregunta_sinCriteriosRechazaLaBusquedaAntesDeConsultarElDAO(
                String competencia, String factor, String nombre) {
            ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                    () -> gestor.buscarPreguntaPorTexto(competencia, factor, nombre));

            assertEquals(List.of("Debe ingresar al menos un criterio de búsqueda."), error.getErrores());
            verifyNoInteractions(daoFactory, preguntaDAO);
        }

        @ParameterizedTest
        @CsvSource({"proy,,", ",alcance,", ",,WbS", "proy,alcance,", "proy,,WbS", ",alcance,WbS"})
        void buscarPregunta_aceptaCriteriosParcialesYDevuelveListaVaciaSiNoHayCoincidencias(
                String competencia, String factor, String nombre) {
            when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
            when(preguntaDAO.buscarPreguntaPorTexto(competencia, factor, nombre)).thenReturn(List.of());

            List<PreguntaResumenDTO> resultado = gestor.buscarPreguntaPorTexto(competencia, factor, nombre);

            assertTrue(resultado.isEmpty());
            verify(preguntaDAO).buscarPreguntaPorTexto(competencia, factor, nombre);
        }

        @Test
        void buscarPregunta_convierteFiltrosEnBlancoANullYConservaElTextoInterior() {
            when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);

            gestor.buscarPreguntaPorTexto("  ", "\t", "  Ruta  crítica \n");

            verify(preguntaDAO).buscarPreguntaPorTexto(null, null, "Ruta  crítica");
        }

        @Test
        void buscarPregunta_recortaFiltrosYMapeaCadaFilaEnElOrdenDelDAO() {
            Competencia competencia = Competencia.builder().nombre("GESTIÓN DE PROYECTOS").build();
            Factor factor = Factor.builder().nombre("GESTIÓN DEL TIEMPO").competencia(competencia).build();
            Pregunta primera = Pregunta.builder().id(9L).nombre("PLAZOS DE ENTREGA")
                    .enunciado("¿CUÁNDO SE ENTREGA?").factor(factor).build();
            Pregunta segunda = Pregunta.builder().id(3L).nombre("SEGUIMIENTO DE PLAZOS")
                    .enunciado("¿CÓMO SE CONTROLA EL AVANCE?").factor(factor).build();
            when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
            when(preguntaDAO.buscarPreguntaPorTexto("Proy", "tiempo", "pLaZos")).thenReturn(List.of(primera, segunda));

            List<PreguntaResumenDTO> resultado = gestor.buscarPreguntaPorTexto(" Proy ", " tiempo ", " pLaZos ");

            assertEquals(List.of(
                    new PreguntaResumenDTO(9L, "PLAZOS DE ENTREGA", "¿CUÁNDO SE ENTREGA?",
                            "GESTIÓN DEL TIEMPO", "GESTIÓN DE PROYECTOS"),
                    new PreguntaResumenDTO(3L, "SEGUIMIENTO DE PLAZOS", "¿CÓMO SE CONTROLA EL AVANCE?",
                            "GESTIÓN DEL TIEMPO", "GESTIÓN DE PROYECTOS")
            ), resultado);
        }
    }

    @Nested
    @DisplayName("CU 021 · Dar de alta una pregunta")
    class Alta {

        @BeforeEach
        void setUp() {
            lenient().when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
            lenient().when(daoFactory.crearCompetenciaDAO()).thenReturn(competenciaDAO);
            lenient().when(daoFactory.crearFactorDAO()).thenReturn(factorDAO);
            lenient().when(daoFactory.crearOpcionRespuestaDAO()).thenReturn(opcionRespuestaDAO);

            conjunto.agregarItem(item(2, "A VECES"));
            conjunto.agregarItem(item(1, "NUNCA"));
            conjunto.agregarItem(item(3, "SIEMPRE"));

            lenient().when(competenciaDAO.buscarPorId(ID_COMPETENCIA)).thenReturn(Optional.of(competencia));
            lenient().when(factorDAO.obtenerPorId(ID_FACTOR)).thenReturn(Optional.of(factor));
            lenient().when(opcionRespuestaDAO.obtenerPorId(ID_CONJUNTO)).thenReturn(Optional.of(conjunto));
        }

        // alta correcta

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
            assertSame(factor, p.getFactor());
            assertSame(conjunto, p.getConjuntoOpciones());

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

        // etapa 1: omisiones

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

        // etapa 2: largos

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

        // etapa 3: referencias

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
            competencia.setActivo(false);
            assertEquals(List.of("La competencia seleccionada no existe."), erroresDeAlta());
        }

        @Test
        void darDeAltaPregunta_FactorDeBaja_InformaSoloElFactor() {
            factor.setActivo(false);
            assertEquals(List.of("El factor seleccionado no existe."), erroresDeAlta());
        }

        @Test
        void darDeAltaPregunta_ConjuntoDeBaja_InformaSoloElConjunto() {
            conjunto.setActivo(false);
            assertEquals(List.of("La opción de respuesta seleccionada no existe."), erroresDeAlta());
        }

        @Test
        void darDeAltaPregunta_FactorDeOtraCompetencia_Falla() {
            factor.setCompetencia(Competencia.builder().id(99L).activo(true).build());
            assertEquals(List.of("El factor seleccionado no pertenece a la competencia seleccionada."), erroresDeAlta());
        }

        // etapa 4: ponderaciones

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

        // etapa 5: existencia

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

        // corte por etapas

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

        // obtenerFactoresPorCompetencia

        @Test
        void obtenerFactoresPorCompetencia_ConId_DevuelveLoDelDao() {
            List<Factor> esperado = List.of(factor);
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

        // auxiliares

        private Pregunta invocar(String nombre, String enunciado, String descripcion, List<OpcionRespuesta> ops) {
            return alta(nombre, enunciado, descripcion, ops, null);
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

    @Nested
    @DisplayName("CU 022 · Modificar una pregunta")
    class Modificacion {

        private final Pregunta pregunta = Pregunta.builder().id(4L).nombre("TAREAS").enunciado("¿DELEGA TAREAS?")
                .descripcion("ORIGINAL").tipo(TipoPregunta.ESCALA).factor(factor).conjuntoOpciones(conjunto).build();
        private final ModificarPreguntaRequestDTO datos = ModificarPreguntaRequestDTO.builder()
                .nombre("  seguimiento ").enunciado(" ¿revisa los resultados? ").descripcion(" detalle ")
                .idConjuntoOpciones(3L)
                .ponderaciones(List.of(new PonderacionOpcionDTO(2, 7.5), new PonderacionOpcionDTO(1, 2.5)))
                .build();

        @BeforeEach
        void prepararPregunta() {
            conjunto.agregarItem(item(1, "NUNCA"));
            conjunto.agregarItem(item(2, "SIEMPRE"));
            pregunta.agregarOpcion(OpcionRespuesta.builder().id(12L).orden(2).texto("SIEMPRE").puntaje(9.0).build());
            pregunta.agregarOpcion(OpcionRespuesta.builder().id(11L).orden(1).texto("NUNCA").puntaje(1.0).build());
            pregunta.agregarOpcion(OpcionRespuesta.builder().id(10L).orden(2).texto("ANTES").puntaje(5.0).activo(false).build());
        }

        @Test
        void obtenerPreguntaPorId_devuelveElDetalleConLasOpcionesActivasOrdenadas() {
            simularConsulta(pregunta);

            PreguntaDTO detalle = gestor.obtenerPreguntaPorId(4L);

            assertEquals(PreguntaDTO.builder()
                    .id(4L).nombre("TAREAS").enunciado("¿DELEGA TAREAS?").descripcion("ORIGINAL").tipo("ESCALA")
                    .idCompetencia(1L).nombreCompetencia("LIDERAZGO").idFactor(2L).nombreFactor("DELEGACIÓN")
                    .idConjuntoOpciones(3L).nombreConjuntoOpciones("FRECUENCIA")
                    .opciones(List.of(new OpcionRespuestaDTO(11L, "NUNCA", 1.0, 1),
                            new OpcionRespuestaDTO(12L, "SIEMPRE", 9.0, 2)))
                    .build(), detalle);
            verify(preguntaDAO).obtenerPorId(4L);
            verifyNoMoreInteractions(preguntaDAO);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(longs = {0, -1})
        void consultarOModificar_conIdInvalidoRechazaAntesDeConsultarElDAO(Long id) {
            assertThrows(ReglaNegocioException.class, () -> gestor.obtenerPreguntaPorId(id));
            assertThrows(ReglaNegocioException.class, () -> gestor.modificarPregunta(id, datos));
            verifyNoInteractions(daoFactory, preguntaDAO, opcionRespuestaDAO);
        }

        @ParameterizedTest
        @ValueSource(strings = {"inexistente", "pregunta", "factor", "competencia"})
        void consultarOModificar_rechazaPreguntasQueYaNoEstanDisponibles(String causa) {
            switch (causa) {
                case "pregunta" -> pregunta.setActivo(false);
                case "factor" -> factor.setActivo(false);
                case "competencia" -> competencia.setActivo(false);
            }
            simularConsulta(causa.equals("inexistente") ? null : pregunta);

            assertThrows(ReglaNegocioException.class, () -> gestor.obtenerPreguntaPorId(4L));
            assertThrows(ReglaNegocioException.class, () -> gestor.modificarPregunta(4L, datos));
            verify(preguntaDAO, never()).modificarPregunta(any());
            verifyNoInteractions(opcionRespuestaDAO);
        }

        @Test
        void modificarPregunta_actualizaLaMismaPreguntaYAsignaPuntajesPorOrden() {
            simularConsulta(pregunta);
            simularConjunto(conjunto);

            PreguntaDTO resultado = gestor.modificarPregunta(4L, datos);

            verify(preguntaDAO).modificarPregunta(same(pregunta));
            verify(preguntaDAO, never()).crearPregunta(any());
            assertEquals(4L, resultado.getId());
            assertSame(factor, pregunta.getFactor());
            assertSame(competencia, pregunta.getFactor().getCompetencia());
            assertEquals(TipoPregunta.ESCALA, pregunta.getTipo());
            assertEquals("SEGUIMIENTO", pregunta.getNombre());
            assertEquals("¿REVISA LOS RESULTADOS?", pregunta.getEnunciado());
            assertEquals("DETALLE", pregunta.getDescripcion());
            assertEquals(List.of(new OpcionRespuestaDTO(11L, "NUNCA", 2.5, 1),
                    new OpcionRespuestaDTO(12L, "SIEMPRE", 7.5, 2)), resultado.getOpciones());
            assertEquals(3, pregunta.getOpciones().size());
            assertEquals(5.0, pregunta.getOpciones().get(2).getPuntaje());
        }

        @Test
        void modificarPregunta_permiteConservarNombreYEnunciadoPropiosYBorrarDescripcion() {
            simularConsulta(pregunta);
            simularConjunto(conjunto);
            datos.setNombre(" tareas ");
            datos.setEnunciado(" ¿delega tareas? ");
            datos.setDescripcion("  ");

            PreguntaDTO resultado = gestor.modificarPregunta(4L, datos);

            verify(preguntaDAO).existeOtraConNombreEnFactor(2L, "TAREAS", 4L);
            verify(preguntaDAO).existeOtraConEnunciadoEnFactor(2L, "¿DELEGA TAREAS?", 4L);
            verify(preguntaDAO).modificarPregunta(same(pregunta));
            assertNull(resultado.getDescripcion());
        }

        @Test
        void modificarPregunta_alAmpliarYReducirElConjuntoConservaLaOpcionSobranteInactiva() {
            simularConsulta(pregunta);
            ConjuntoOpciones nuevo = ConjuntoOpciones.builder().id(5L).nombre("ACUERDO").build();
            nuevo.agregarItem(item(1, "DE ACUERDO"));
            nuevo.agregarItem(item(2, "NEUTRAL"));
            nuevo.agregarItem(item(3, "EN DESACUERDO"));
            List<PonderacionOpcionDTO> originales = datos.getPonderaciones();
            datos.setIdConjuntoOpciones(5L);
            datos.setPonderaciones(List.of(new PonderacionOpcionDTO(1, 8.0), new PonderacionOpcionDTO(2, 2.0),
                    new PonderacionOpcionDTO(3, 0.0)));
            simularConjunto(nuevo);

            PreguntaDTO ampliada = gestor.modificarPregunta(4L, datos);

            assertSame(nuevo, pregunta.getConjuntoOpciones());
            assertEquals(5L, ampliada.getIdConjuntoOpciones());
            assertEquals(List.of(new OpcionRespuestaDTO(11L, "DE ACUERDO", 8.0, 1),
                    new OpcionRespuestaDTO(12L, "NEUTRAL", 2.0, 2),
                    new OpcionRespuestaDTO(null, "EN DESACUERDO", 0.0, 3)), ampliada.getOpciones());
            OpcionRespuesta sobrante = pregunta.getOpciones().stream()
                    .filter(o -> o.getOrden() == 3).findFirst().orElseThrow();
            assertSame(pregunta, sobrante.getPregunta());

            datos.setIdConjuntoOpciones(3L);
            datos.setPonderaciones(originales);
            simularConjunto(conjunto);
            PreguntaDTO reducida = gestor.modificarPregunta(4L, datos);

            assertFalse(sobrante.getActivo());
            assertTrue(pregunta.getOpciones().contains(sobrante));
            assertEquals(List.of(new OpcionRespuestaDTO(11L, "NUNCA", 2.5, 1),
                    new OpcionRespuestaDTO(12L, "SIEMPRE", 7.5, 2)), reducida.getOpciones());
            verify(preguntaDAO, times(2)).modificarPregunta(same(pregunta));
        }

        @ParameterizedTest
        @CsvSource({"true,false", "false,true", "true,true"})
        void modificarPregunta_rechazaDuplicadosDeOtraPreguntaDelFactor(boolean nombre, boolean enunciado) {
            simularConsulta(pregunta);
            simularConjunto(conjunto);
            when(preguntaDAO.existeOtraConNombreEnFactor(2L, "SEGUIMIENTO", 4L)).thenReturn(nombre);
            when(preguntaDAO.existeOtraConEnunciadoEnFactor(2L, "¿REVISA LOS RESULTADOS?", 4L)).thenReturn(enunciado);

            List<String> errores = erroresAlModificar();

            assertEquals(nombre, errores.stream().anyMatch(e -> e.contains("nombre de pregunta")));
            assertEquals(enunciado, errores.stream().anyMatch(e -> e.contains("enunciado")));
        }

        @Test
        void modificarPregunta_rechazaUnaSolicitudNula() {
            simularConsulta(pregunta);
            assertThrows(ReglaNegocioException.class, () -> gestor.modificarPregunta(4L, null));
            verify(preguntaDAO, never()).modificarPregunta(any());
        }

        @Test
        void modificarPregunta_informaJuntasLasOmisiones() {
            simularConsulta(pregunta);
            datos.setNombre(" ");
            datos.setEnunciado(null);
            datos.setIdConjuntoOpciones(null);

            assertEquals(List.of("El campo Nombre de Pregunta es obligatorio.", "El campo Pregunta es obligatorio.",
                    "El campo Opción de Respuesta es obligatorio."), erroresAlModificar());
            verifyNoInteractions(opcionRespuestaDAO);
        }

        @Test
        void modificarPregunta_rechazaTextosQueSuperanLosLimites() {
            simularConsulta(pregunta);
            datos.setNombre("a".repeat(151));
            datos.setEnunciado("a".repeat(1001));
            datos.setDescripcion("a".repeat(501));

            assertEquals(3, erroresAlModificar().size());
            verifyNoInteractions(opcionRespuestaDAO);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void modificarPregunta_rechazaConjuntoInactivoOInexistente(boolean existe) {
            simularConsulta(pregunta);
            datos.setIdConjuntoOpciones(5L);
            simularConjunto(existe ? ConjuntoOpciones.builder().id(5L).activo(false).build() : null);

            assertEquals(List.of("La opción de respuesta seleccionada no existe."), erroresAlModificar());
        }

        @Test
        void modificarPregunta_exigeUnaPonderacionParaCadaOpcionAunqueLaSumaSeaDiez() {
            simularConsulta(pregunta);
            simularConjunto(conjunto);
            datos.setPonderaciones(List.of(new PonderacionOpcionDTO(1, 10.0)));

            assertEquals(List.of("Faltan ponderaciones para las opciones: [2]."), erroresAlModificar());
        }

        @Test
        void modificarPregunta_exigePonderacionesConOrdenYPuntaje() {
            simularConsulta(pregunta);
            datos.setPonderaciones(List.of(new PonderacionOpcionDTO(null, null)));

            assertEquals(List.of("La ponderación 1 no tiene orden de opción.",
                    "La ponderación 1 no tiene puntaje."), erroresAlModificar());
            verifyNoInteractions(opcionRespuestaDAO);
        }

        @ParameterizedTest
        @CsvSource({
                "1, 4, 1, 6, repetidas",
                "1, 4, 3, 6, no pertenecen",
                "1, -1, 2, 10, mayor o igual a 0",
                "1, 11, 2, 0, no puede superar",
                "1, 4, 2, 5, deben sumar 10"
        })
        void modificarPregunta_rechazaPonderacionesInvalidas(int orden1, double puntaje1,
                                                             int orden2, double puntaje2, String motivo) {
            simularConsulta(pregunta);
            simularConjunto(conjunto);
            datos.setPonderaciones(List.of(new PonderacionOpcionDTO(orden1, puntaje1),
                    new PonderacionOpcionDTO(orden2, puntaje2)));

            assertTrue(erroresAlModificar().stream().anyMatch(e -> e.contains(motivo)));
        }

        private void simularConjunto(ConjuntoOpciones resultado) {
            when(daoFactory.crearOpcionRespuestaDAO()).thenReturn(opcionRespuestaDAO);
            when(opcionRespuestaDAO.obtenerPorId(datos.getIdConjuntoOpciones())).thenReturn(Optional.ofNullable(resultado));
        }

        private List<String> erroresAlModificar() {
            ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                    () -> gestor.modificarPregunta(4L, datos));
            verify(preguntaDAO, never()).modificarPregunta(any());
            assertEquals("TAREAS", pregunta.getNombre());
            assertEquals("¿DELEGA TAREAS?", pregunta.getEnunciado());
            assertEquals("ORIGINAL", pregunta.getDescripcion());
            assertSame(conjunto, pregunta.getConjuntoOpciones());
            assertEquals(List.of(9.0, 1.0, 5.0), pregunta.getOpciones().stream().map(OpcionRespuesta::getPuntaje).toList());
            return error.getErrores();
        }
    }

    @Nested
    @DisplayName("CU 023 · Dar de baja una pregunta")
    class Baja {

        private final Pregunta pregunta = Pregunta.builder().id(4L).nombre("Asignación de tareas").factor(factor).build();

        @Test
        void darDeBajaPregunta_devuelveElNombreOriginalYAuditaLaBajaUnaSolaVez() {
            simularConsulta(pregunta);

            String nombre = gestor.darDeBajaPregunta(4L, "mgarcia");

            assertEquals("Asignación de tareas", nombre);
            InOrder orden = inOrder(preguntaDAO, servicioAuditoria);
            orden.verify(preguntaDAO).obtenerPorId(4L);
            orden.verify(preguntaDAO).eliminarPregunta(4L);
            orden.verify(servicioAuditoria).registrarAuditoria(
                    "Baja de la pregunta 'Asignación de tareas' (ID 4)", "Pregunta", "mgarcia");
            verifyNoMoreInteractions(preguntaDAO, servicioAuditoria);
        }

        @Test
        void darDeBajaPregunta_rechazaUnaPreguntaInexistente() {
            verificarRechazoSinBajaNiAuditoria(null);
        }

        @Test
        void darDeBajaPregunta_rechazaUnaPreguntaInactiva() {
            pregunta.setActivo(false);
            verificarRechazoSinBajaNiAuditoria(pregunta);
        }

        @Test
        void darDeBajaPregunta_rechazaUnaPreguntaConFactorInactivo() {
            factor.setActivo(false);
            verificarRechazoSinBajaNiAuditoria(pregunta);
        }

        @Test
        void darDeBajaPregunta_rechazaUnaPreguntaConCompetenciaInactiva() {
            competencia.setActivo(false);
            verificarRechazoSinBajaNiAuditoria(pregunta);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(longs = {0, -1})
        void darDeBajaPregunta_rechazaUnIdInvalidoAntesDeConsultar(Long id) {
            ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                    () -> gestor.darDeBajaPregunta(id, "mgarcia"));

            assertEquals("Debe seleccionar una pregunta válida.", error.getMessage());
            verifyNoInteractions(daoFactory, preguntaDAO, servicioAuditoria);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        void darDeBajaPregunta_exigeElUsuarioResponsableAntesDeConsultar(String usuario) {
            ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                    () -> gestor.darDeBajaPregunta(4L, usuario));

            assertEquals("Debe indicar el usuario responsable de la operación.", error.getMessage());
            verifyNoInteractions(daoFactory, preguntaDAO, servicioAuditoria);
        }

        @Test
        void darDeBajaPregunta_noAuditaSiFallaLaBaja() {
            simularConsulta(pregunta);
            IllegalStateException fallo = new IllegalStateException("No se pudo guardar la baja.");
            doThrow(fallo).when(preguntaDAO).eliminarPregunta(4L);

            assertSame(fallo, assertThrows(IllegalStateException.class,
                    () -> gestor.darDeBajaPregunta(4L, "mgarcia")));
            verifyNoInteractions(servicioAuditoria);
        }

        @Test
        void darDeBajaPregunta_propagaElErrorDeAuditoria() {
            simularConsulta(pregunta);
            ReglaNegocioException fallo = new ReglaNegocioException("No se encontró al consultor responsable de la operación.");
            doThrow(fallo).when(servicioAuditoria).registrarAuditoria(anyString(), anyString(), anyString());

            assertSame(fallo, assertThrows(ReglaNegocioException.class,
                    () -> gestor.darDeBajaPregunta(4L, "mgarcia")));
            verify(preguntaDAO).eliminarPregunta(4L);
        }

        private void verificarRechazoSinBajaNiAuditoria(Pregunta resultado) {
            simularConsulta(resultado);

            ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                    () -> gestor.darDeBajaPregunta(4L, "mgarcia"));

            assertEquals("La pregunta seleccionada no existe o está inactiva.", error.getMessage());
            verify(preguntaDAO).obtenerPorId(4L);
            verify(preguntaDAO, never()).eliminarPregunta(any());
            verifyNoInteractions(servicioAuditoria);
        }
    }
}
