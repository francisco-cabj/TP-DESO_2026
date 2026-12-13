package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.OpcionRespuestaDAO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.ItemConjunto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorOpcionesRespuestaTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @InjectMocks
    private GestorOpcionesRespuesta gestorOpcionesRespuesta;

    @BeforeEach
    void setUp() {
        lenient().when(daoFactory.crearOpcionRespuestaDAO()).thenReturn(opcionRespuestaDAO);
    }

    // ---------- Helpers ----------

    private ItemConjunto item(Integer orden, String descripcion) {
        return ItemConjunto.builder()
                .orden(orden)
                .descripcion(descripcion)
                .build();
    }

    private List<ItemConjunto> itemsValidos() {
        return Arrays.asList(item(1, "Bajo"), item(2, "Alto"));
    }

    // ---------- Caso 1: alta correcta ----------

    @Test
    void darDeAltaOpcion_Exitoso_NormalizaYOrdenaItems() {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(false);
        List<ItemConjunto> opciones = Arrays.asList(
                item(3, "  muy alto "),
                item(1, " nulo "),
                item(2, "  medio  ")
        );

        gestorOpcionesRespuesta.darDeAltaOpcion("  escala ", " mide la intensidad ", opciones);

        ArgumentCaptor<ConjuntoOpciones> captor = ArgumentCaptor.forClass(ConjuntoOpciones.class);
        verify(opcionRespuestaDAO).crearOpcionRespuesta(captor.capture());
        ConjuntoOpciones guardado = captor.getValue();

        assertEquals("ESCALA", guardado.getNombre());
        assertEquals("MIDE LA INTENSIDAD", guardado.getDescripcion());
        assertTrue(guardado.getActivo());

        List<ItemConjunto> items = guardado.getItems();
        assertEquals(3, items.size());
        assertEquals(1, items.get(0).getOrden().intValue());
        assertEquals(2, items.get(1).getOrden().intValue());
        assertEquals(3, items.get(2).getOrden().intValue());
        assertEquals("NULO", items.get(0).getDescripcion());
        assertEquals("MEDIO", items.get(1).getDescripcion());
        assertEquals("MUY ALTO", items.get(2).getDescripcion());
        for (ItemConjunto it : items) {
            assertSame(guardado, it.getConjuntoOpciones());
        }
    }

    // ---------- Caso 2: omisiones ----------

    @Test
    void darDeAltaOpcion_TodoNull_LanzaTresOmisiones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion(null, null, null));

        assertEquals(List.of(
                "El campo Nombre es obligatorio.",
                "El campo Descripción es obligatorio.",
                "Debe cargar al menos 2 opciones de respuesta."
        ), ex.getErrores());
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_TextosEnBlanco_LanzaOmisionesDeNombreYDescripcion() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("   ", "\t", itemsValidos()));

        assertEquals(List.of(
                "El campo Nombre es obligatorio.",
                "El campo Descripción es obligatorio."
        ), ex.getErrores());
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_ListaVacia_LanzaErrorMinimoOpciones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", List.of()));

        assertEquals(1, ex.getErrores().size());
        assertEquals("Debe cargar al menos 2 opciones de respuesta.", ex.getErrores().get(0));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_UnSoloItem_LanzaErrorMinimoOpciones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", List.of(item(1, "Uno"))));

        assertEquals(1, ex.getErrores().size());
        assertEquals("Debe cargar al menos 2 opciones de respuesta.", ex.getErrores().get(0));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 3: opciones incompletas ----------

    @Test
    void darDeAltaOpcion_OpcionesIncompletas_LanzaCuatroErrores() {
        List<ItemConjunto> opciones = Arrays.asList(
                item(null, "Uno"),
                item(2, null),
                null
        );

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", opciones));

        assertEquals(4, ex.getErrores().size());
        assertTrue(ex.getErrores().contains("La opción 1 no tiene orden de visualización."));
        assertTrue(ex.getErrores().contains("La opción 2 no tiene descripción."));
        assertTrue(ex.getErrores().contains("La opción 3 no tiene orden de visualización."));
        assertTrue(ex.getErrores().contains("La opción 3 no tiene descripción."));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 4: largos ----------

    @Test
    void darDeAltaOpcion_LargosSuperados_LanzaTresErrores() {
        String nombre = "A".repeat(151);
        String descripcion = "D".repeat(501);
        List<ItemConjunto> opciones = Arrays.asList(
                item(1, "X".repeat(501)),
                item(2, "Y")
        );

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion(nombre, descripcion, opciones));

        assertEquals(3, ex.getErrores().size());
        assertTrue(ex.getErrores().contains("El campo Nombre no puede superar los 150 caracteres."));
        assertTrue(ex.getErrores().contains("El campo Descripción no puede superar los 500 caracteres."));
        assertTrue(ex.getErrores().contains(
                "La descripción de la opción 1 no puede superar los 500 caracteres."));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_EnElLimite_Guarda() {
        String nombre = "A".repeat(150);
        String descripcion = "D".repeat(500);
        List<ItemConjunto> opciones = Arrays.asList(
                item(1, "X".repeat(500)),
                item(2, "Y")
        );
        when(opcionRespuestaDAO.existePorNombre(nombre)).thenReturn(false);

        gestorOpcionesRespuesta.darDeAltaOpcion(nombre, descripcion, opciones);

        verify(opcionRespuestaDAO).crearOpcionRespuesta(any(ConjuntoOpciones.class));
    }

    // ---------- Caso 5: nombre repetido ----------

    @Test
    void darDeAltaOpcion_NombreRepetido_LanzaYaExiste() {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("  escala ", "desc", itemsValidos()));

        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("ya existe"));
        verify(opcionRespuestaDAO).existePorNombre("ESCALA");
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 6: orden no consecutivo ----------

    @ParameterizedTest
    @CsvSource({"1,3", "1,1", "2,3", "0,1"})
    void darDeAltaOpcion_OrdenNoConsecutivo_LanzaError(int orden1, int orden2) {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(false);
        List<ItemConjunto> opciones = Arrays.asList(item(orden1, "Bajo"), item(orden2, "Alto"));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", opciones));

        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("consecutivo"));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 7: descripción repetida ----------

    @Test
    void darDeAltaOpcion_DescripcionRepetida_LanzaError() {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(false);
        List<ItemConjunto> opciones = Arrays.asList(item(1, "a"), item(2, " A "));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", opciones));

        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("repetida"));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 8: prioridad de etapas ----------

    @Test
    void darDeAltaOpcion_NombreRepetidoYOrdenInvalido_InformaSoloNombre() {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(true);
        List<ItemConjunto> opciones = Arrays.asList(item(1, "a"), item(3, "b"));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", opciones));

        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("ya existe"));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_OrdenInvalidoYDescripcionRepetida_InformaSoloOrden() {
        when(opcionRespuestaDAO.existePorNombre("ESCALA")).thenReturn(false);
        List<ItemConjunto> opciones = Arrays.asList(item(1, "a"), item(3, " A "));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion("ESCALA", "desc", opciones));

        assertEquals(1, ex.getErrores().size());
        assertTrue(ex.getErrores().get(0).contains("consecutivo"));
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    @Test
    void darDeAltaOpcion_ConOmisiones_NoConsultaExistePorNombre() {
        assertThrows(ReglaNegocioException.class,
                () -> gestorOpcionesRespuesta.darDeAltaOpcion(null, "desc", itemsValidos()));

        verify(opcionRespuestaDAO, never()).existePorNombre(anyString());
        verify(opcionRespuestaDAO, never()).crearOpcionRespuesta(any());
    }

    // ---------- Caso 10: buscarOpciones ----------

    @Test
    void buscarOpciones_TextoConEspacios_RecortaYDevuelveListaDelDao() {
        ConjuntoOpciones conjunto = ConjuntoOpciones.builder()
                .nombre("ESCALA")
                .descripcion("MIDE LA INTENSIDAD")
                .build();
        List<ConjuntoOpciones> esperado = List.of(conjunto);
        when(opcionRespuestaDAO.buscarOpciones("esc")).thenReturn(esperado);

        List<ConjuntoOpciones> resultado = gestorOpcionesRespuesta.buscarOpciones("  esc ");

        verify(opcionRespuestaDAO).buscarOpciones("esc");
        assertSame(esperado, resultado);
    }

    @Test
    void buscarOpciones_Null_LlegaComoNull() {
        List<ConjuntoOpciones> esperado = List.of();
        when(opcionRespuestaDAO.buscarOpciones(null)).thenReturn(esperado);

        List<ConjuntoOpciones> resultado = gestorOpcionesRespuesta.buscarOpciones(null);

        verify(opcionRespuestaDAO).buscarOpciones(null);
        assertSame(esperado, resultado);
    }

    @Test
    void buscarOpciones_SoloEspacios_LlegaComoNull() {
        List<ConjuntoOpciones> esperado = List.of();
        when(opcionRespuestaDAO.buscarOpciones(null)).thenReturn(esperado);

        List<ConjuntoOpciones> resultado = gestorOpcionesRespuesta.buscarOpciones("   ");

        verify(opcionRespuestaDAO).buscarOpciones(null);
        assertSame(esperado, resultado);
    }
}
