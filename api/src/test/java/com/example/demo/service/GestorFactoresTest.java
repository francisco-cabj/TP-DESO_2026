package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.FactorDAO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorFactoresTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private FactorDAO factorDAO;

    @InjectMocks
    private GestorFactores gestorFactores;

    private Competencia competencia;

    @BeforeEach
    void setUp() {
        lenient().when(daoFactory.crearFactorDAO()).thenReturn(factorDAO);
        competencia = Competencia.builder()
                .id(1L)
                .nombre("GESTIÓN DE PROYECTOS")
                .descripcion("COMPETENCIA TÉCNICA")
                .tipo("TECNICA")
                .activo(true)
                .build();
    }

    @Test
    void darDeAltaFactor_Exitoso_ConvierteAMayusculas() {
        when(factorDAO.existePorNombre("GESTIÓN DEL ALCANCE")).thenReturn(false);
        when(factorDAO.existeNroOrdenEnCompetencia(1L, 1)).thenReturn(false);

        Factor creado = gestorFactores.darDeAltaFactor(
                "FAC01", "gestión del alcance", "definición de wbs", competencia, 1
        );

        assertEquals("GESTIÓN DEL ALCANCE", creado.getNombre());
        assertEquals("DEFINICIÓN DE WBS", creado.getDescripcion());
        assertEquals(1, creado.getNroOrden());
        verify(factorDAO).crearFactor(any(Factor.class));
    }

    @Test
    void darDeAltaFactor_CamposVacios_LanzaTodasLasOmisiones() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorFactores.darDeAltaFactor("", "", null, null, null));

        assertEquals(5, ex.getErrores().size());
        verify(factorDAO, never()).crearFactor(any());
    }

    @Test
    void darDeAltaFactor_NombreDuplicado_LanzaExcepcion() {
        when(factorDAO.existePorNombre("COMPROMISO")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> gestorFactores.darDeAltaFactor("FAC02", "compromiso", "desc", competencia, 1));
    }

    @Test
    void darDeAltaFactor_NroOrdenRepetidoEnCompetencia_LanzaExcepcion() {
        when(factorDAO.existePorNombre("CREDIBILIDAD")).thenReturn(false);
        when(factorDAO.existeNroOrdenEnCompetencia(1L, 1)).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> gestorFactores.darDeAltaFactor("FAC03", "credibilidad", "desc", competencia, 1));
    }

    @Test
    void buscarFactor_FiltraYRetornaLista() {
        Factor f = Factor.builder().id(1L).nombre("COMPROMISO").nroOrden(1).competencia(competencia).build();
        when(factorDAO.buscarFactor("GESTIÓN", "COMP")).thenReturn(List.of(f));

        List<Factor> res = gestorFactores.buscarFactor(" GESTIÓN ", " COMP ");

        assertEquals(1, res.size());
        assertEquals("COMPROMISO", res.get(0).getNombre());
    }
}