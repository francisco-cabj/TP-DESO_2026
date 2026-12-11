package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dto.AltaCompetenciaRequestDTO;
import com.example.demo.dto.CompetenciaDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private CompetenciaDAO competenciaDAO;

    private GestorCompetencias gestorCompetencias;

    @BeforeEach
    void setUp() {
        when(daoFactory.crearCompetenciaDAO()).thenReturn(competenciaDAO);
        gestorCompetencias = new GestorCompetencias(daoFactory);
    }

    @Test
    void buscarCompetencias_sinFiltro_devuelveTodasLasActivas() {
        when(competenciaDAO.buscarTodasActivas()).thenReturn(List.of(
                Competencia.builder().id(1L).codigo("COMP-001").nombre("GESTIÓN DE PROYECTOS")
                        .descripcion("DESC").tipo("TECNICA").activo(true).build()
        ));

        List<CompetenciaDTO> resultado = gestorCompetencias.buscarCompetencias("   ");

        assertEquals(1, resultado.size());
        assertEquals("COMP-001", resultado.get(0).getCodigo());
        verify(competenciaDAO).buscarTodasActivas();
        verify(competenciaDAO, never()).buscarPorNombreContiene(any());
    }

    @Test
    void buscarCompetencias_conFiltro_buscaPorContiene() {
        when(competenciaDAO.buscarPorNombreContiene("leal")).thenReturn(List.of(
                Competencia.builder().id(2L).codigo("COMP-002").nombre("LEALTAD")
                        .descripcion("DESC").tipo("ACTITUDINAL").activo(true).build()
        ));

        List<CompetenciaDTO> resultado = gestorCompetencias.buscarCompetencias(" leal ");

        assertEquals(1, resultado.size());
        assertEquals("LEALTAD", resultado.get(0).getNombre());
        verify(competenciaDAO).buscarPorNombreContiene("leal");
    }

    @Test
    void darDeAltaCompetencia_datosValidosTecnica_normalizaMayusculasYGuarda() {
        AltaCompetenciaRequestDTO req = AltaCompetenciaRequestDTO.builder()
                .codigo("comp-003")
                .nombre("arquitectura cloud")
                .descripcion("diseño en aws")
                .tipo("tecnica")
                .tecnologia("aws")
                .comportamiento("ignorado")
                .build();

        when(competenciaDAO.existePorCodigo("COMP-003")).thenReturn(false);
        when(competenciaDAO.existePorNombre("ARQUITECTURA CLOUD")).thenReturn(false);
        when(competenciaDAO.guardar(any(Competencia.class))).thenAnswer(inv -> {
            Competencia c = inv.getArgument(0);
            c.setId(3L);
            return c;
        });

        CompetenciaDTO dto = gestorCompetencias.darDeAltaCompetencia(req);

        assertEquals(3L, dto.getId());
        assertEquals("COMP-003", dto.getCodigo());
        assertEquals("ARQUITECTURA CLOUD", dto.getNombre());
        assertEquals("AWS", dto.getTecnologia());
        assertNull(dto.getComportamiento());
    }

    @Test
    void darDeAltaCompetencia_camposVacios_acumulaTodosLosErrores() {
        AltaCompetenciaRequestDTO req = AltaCompetenciaRequestDTO.builder()
                .codigo("")
                .nombre("  ")
                .descripcion(null)
                .tipo("")
                .build();

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> gestorCompetencias.darDeAltaCompetencia(req)
        );

        assertEquals(4, ex.getErrores().size());
        verify(competenciaDAO, never()).guardar(any());
    }

    @Test
    void darDeAltaCompetencia_codigoYNombreDuplicados_lanzaExcepcionConAmbos() {
        AltaCompetenciaRequestDTO req = AltaCompetenciaRequestDTO.builder()
                .codigo("COMP-001")
                .nombre("GESTIÓN DE PROYECTOS")
                .descripcion("DESCRIPCIÓN")
                .tipo("TECNICA")
                .build();

        when(competenciaDAO.existePorCodigo("COMP-001")).thenReturn(true);
        when(competenciaDAO.existePorNombre("GESTIÓN DE PROYECTOS")).thenReturn(true);

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> gestorCompetencias.darDeAltaCompetencia(req)
        );

        assertEquals(2, ex.getErrores().size());
        verify(competenciaDAO, never()).guardar(any());
    }
}
