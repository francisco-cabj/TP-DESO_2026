package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.PreguntaDAO;
import com.example.demo.dto.PreguntaResumenDTO;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import com.example.demo.model.Pregunta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasBusquedaTest {

    @Mock
    private DAOFactory daoFactory;

    @Mock
    private PreguntaDAO preguntaDAO;

    @InjectMocks
    private GestorPreguntas gestorPreguntas;

    @ParameterizedTest
    @CsvSource({",,", "'','',''", "'   ',,'  '"})
    void buscarPregunta_sinCriteriosRechazaLaBusquedaAntesDeConsultarElDAO(
            String competencia, String factor, String nombre) {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> gestorPreguntas.buscarPreguntaPorTexto(competencia, factor, nombre));

        assertEquals(List.of("Debe ingresar al menos un criterio de búsqueda."), error.getErrores());
        verifyNoInteractions(daoFactory, preguntaDAO);
    }

    @ParameterizedTest
    @CsvSource({"proy,,", ",alcance,", ",,WbS", "proy,alcance,", "proy,,WbS", ",alcance,WbS"})
    void buscarPregunta_aceptaCriteriosParcialesYDevuelveListaVaciaSiNoHayCoincidencias(
            String competencia, String factor, String nombre) {
        when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);
        when(preguntaDAO.buscarPreguntaPorTexto(competencia, factor, nombre)).thenReturn(List.of());

        List<PreguntaResumenDTO> resultado = gestorPreguntas.buscarPreguntaPorTexto(competencia, factor, nombre);

        assertTrue(resultado.isEmpty());
        verify(preguntaDAO).buscarPreguntaPorTexto(competencia, factor, nombre);
    }

    @Test
    void buscarPregunta_convierteFiltrosEnBlancoANullYConservaElTextoInterior() {
        when(daoFactory.crearPreguntaDAO()).thenReturn(preguntaDAO);

        gestorPreguntas.buscarPreguntaPorTexto("  ", "\t", "  Ruta  crítica \n");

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

        List<PreguntaResumenDTO> resultado = gestorPreguntas.buscarPreguntaPorTexto(" Proy ", " tiempo ", " pLaZos ");

        assertEquals(List.of(
                new PreguntaResumenDTO(9L, "PLAZOS DE ENTREGA", "¿CUÁNDO SE ENTREGA?",
                        "GESTIÓN DEL TIEMPO", "GESTIÓN DE PROYECTOS"),
                new PreguntaResumenDTO(3L, "SEGUIMIENTO DE PLAZOS", "¿CÓMO SE CONTROLA EL AVANCE?",
                        "GESTIÓN DEL TIEMPO", "GESTIÓN DE PROYECTOS")
        ), resultado);
    }
}
