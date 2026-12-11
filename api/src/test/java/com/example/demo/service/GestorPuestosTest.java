package com.example.demo.service;

import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.PuestoDAO;
import com.example.demo.dto.AltaPuestoRequestDTO;
import com.example.demo.dto.CompetenciaRequeridaDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Empresa;
import com.example.demo.model.Puesto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorPuestosTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private GestorPuestos gestorPuestos;

    @BeforeEach
    void setUp() {
        lenient().when(daoFactory.crearPuestoDAO()).thenReturn(puestoDAO);
        lenient().when(daoFactory.crearCompetenciaDAO()).thenReturn(competenciaDAO);
    }

    @Test
    void buscarPuestos_delegaEnDAO() {
        Puesto p = Puesto.builder().codigo("DEV-01").nombre("DEVELOPER").build();
        when(puestoDAO.buscarPuestos("DEV", "", "")).thenReturn(List.of(p));

        List<Puesto> resultado = gestorPuestos.buscarPuestos("DEV", "", "");

        assertEquals(1, resultado.size());
        assertEquals("DEV-01", resultado.get(0).getCodigo());
    }

    @Test
    void darDeAltaPuesto_datosValidos_normalizaYGuarda() {
        Empresa empresa = Empresa.builder().id(1L).nombre("MERCADO LIBRE").build();
        Competencia comp = Competencia.builder().id(10L).nombre("JAVA").activo(true).build();

        when(puestoDAO.existePorCodigo("QA-01")).thenReturn(false);
        when(puestoDAO.existePorNombre("ANALISTA QA")).thenReturn(false);
        when(puestoDAO.buscarEmpresaPorId(1L)).thenReturn(Optional.of(empresa));
        when(competenciaDAO.buscarPorId(10L)).thenReturn(Optional.of(comp));
        when(puestoDAO.guardar(any(Puesto.class))).thenAnswer(inv -> inv.getArgument(0));

        AltaPuestoRequestDTO req = AltaPuestoRequestDTO.builder()
                .codigo("  qa-01 ")
                .nombre(" analista qa ")
                .descripcion(" pruebas automatizadas ")
                .idEmpresa(1L)
                .competenciasRequeridas(List.of(
                        CompetenciaRequeridaDTO.builder().idCompetencia(10L).puntajeMinimo(7.5).build()
                ))
                .build();

        Puesto creado = gestorPuestos.darDeAltaPuesto(req);

        assertEquals("QA-01", creado.getCodigo());
        assertEquals("ANALISTA QA", creado.getNombre());
        assertEquals("PRUEBAS AUTOMATIZADAS", creado.getDescripcion());
        assertTrue(creado.getActivo());
        assertEquals(1, creado.getCompetenciasRequeridas().size());
        verify(puestoDAO).guardar(any(Puesto.class));
    }

    @Test
    void darDeAltaPuesto_codigoYNombreDuplicados_lanzaExcepcion() {
        when(puestoDAO.existePorCodigo("DEV-SR-01")).thenReturn(true);
        when(puestoDAO.existePorNombre("DESARROLLADOR JAVA SENIOR")).thenReturn(true);
        when(puestoDAO.buscarEmpresaPorId(1L)).thenReturn(Optional.of(Empresa.builder().id(1L).build()));
        when(competenciaDAO.buscarPorId(10L)).thenReturn(Optional.of(Competencia.builder().id(10L).activo(true).build()));

        AltaPuestoRequestDTO req = AltaPuestoRequestDTO.builder()
                .codigo("DEV-SR-01")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .descripcion("DESC")
                .idEmpresa(1L)
                .competenciasRequeridas(List.of(
                        CompetenciaRequeridaDTO.builder().idCompetencia(10L).puntajeMinimo(8.0).build()
                ))
                .build();

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorPuestos.darDeAltaPuesto(req));

        assertEquals(2, ex.getErrores().size());
        verify(puestoDAO, never()).guardar(any());
    }

    @Test
    void darDeAltaPuesto_sinCompetenciasOPuntajeInvalido_lanzaExcepcion() {
        when(puestoDAO.existePorCodigo("NEW-01")).thenReturn(false);
        when(puestoDAO.existePorNombre("NUEVO PUESTO")).thenReturn(false);
        when(puestoDAO.buscarEmpresaPorId(1L)).thenReturn(Optional.of(Empresa.builder().id(1L).build()));
        when(competenciaDAO.buscarPorId(10L)).thenReturn(Optional.of(Competencia.builder().id(10L).nombre("JAVA").activo(true).build()));

        AltaPuestoRequestDTO req = AltaPuestoRequestDTO.builder()
                .codigo("NEW-01")
                .nombre("NUEVO PUESTO")
                .descripcion("DESC")
                .idEmpresa(1L)
                .competenciasRequeridas(List.of(
                        CompetenciaRequeridaDTO.builder().idCompetencia(10L).puntajeMinimo(12.0).build()
                ))
                .build();

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> gestorPuestos.darDeAltaPuesto(req));

        assertTrue(ex.getErrores().get(0).contains("entre 0 y 10"));
    }
}