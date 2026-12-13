package com.example.demo.integracion;

import com.example.demo.dao.PreguntaDAO;
import com.example.demo.model.Pregunta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Requiere PostgreSQL con database/schema.sql aplicado. Cada prueba usa sus propias tablas temporales.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/cu020-preguntas.sql")
class PreguntaPostgresIntegracionTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PreguntaDAO preguntaDAO;

    @Test
    void listadoYConteoExcluyenBajasDeLaPreguntaFactorYCompetencia() {
        assertEquals(List.of(8L, 3L, 2L), preguntaDAO.obtenerPreguntasPorFactor(1L)
                .stream().map(Pregunta::getId).toList());
        assertEquals(3, preguntaDAO.contarPreguntasActivasPorFactor(1L));
        for (long id : new long[]{4L, 5L}) {
            assertTrue(preguntaDAO.obtenerPreguntasActivasPorFactor(id).isEmpty());
            assertEquals(0, preguntaDAO.contarPreguntasActivasPorFactor(id));
        }
    }

    @Test
    void validaNombreYEnunciadoSoloEntreActivasDelMismoFactor() {
        assertTrue(preguntaDAO.existePorNombreEnFactor(1L, " control wbs "));
        assertTrue(preguntaDAO.existePorEnunciadoEnFactor(1L, " ¿quién recibe el entregable? "));
        assertFalse(preguntaDAO.existePorNombreEnFactor(2L, "CONTROL WBS"));
        assertFalse(preguntaDAO.existePorNombreEnFactor(1L, "CONTROL ANTERIOR"));
        assertFalse(preguntaDAO.existePorEnunciadoEnFactor(1L, "Pregunta dada de baja"));
    }

    @Test
    void buscaPorNombreParcialExcluyeBajasYOrdenaPorCompetenciaFactorYNombre() throws Exception {
        mvc.perform(get("/api/preguntas").param("nombrePregunta", "  oNtRo  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(4, 3, 2, 1)));
    }

    @Test
    void combinaLosTresCriteriosConY() throws Exception {
        mvc.perform(get("/api/preguntas")
                        .param("competencia", "RoYe")
                        .param("factor", "lCan")
                        .param("nombrePregunta", "control"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(3, 2)))
                .andExpect(jsonPath("$[0].nombreCompetencia").value("PROYECTOS"))
                .andExpect(jsonPath("$[0].nombreFactor").value("ALCANCE"))
                .andExpect(jsonPath("$[0].nombre").value("CONTROL DE ENTREGAS"))
                .andExpect(jsonPath("$[0].enunciado").value("¿Quién recibe el entregable?"));
    }

    @Test
    void devuelveListaVaciaSiLaCompetenciaNoCorrespondeAlFactor() throws Exception {
        mvc.perform(get("/api/preguntas").param("competencia", "leal").param("factor", "tiempo"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @ParameterizedTest
    @CsvSource({"%,8", "_,9", "wbs,2"})
    void buscaTextoLiteralSoloEnElNombre(String filtro, int idEsperado) throws Exception {
        mvc.perform(get("/api/preguntas").param("nombrePregunta", filtro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(idEsperado)));
    }

    @Test
    void unaPreguntaDadaDeAltaEnElCU021ApareceEnLaGrillaDelCU020() throws Exception {
        mvc.perform(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idCompetencia": 1, "idFactor": 1, "idConjuntoOpciones": 1,
                                  "nombre": "nueva prueba", "enunciado": "¿Está claro el alcance?",
                                  "ponderaciones": [{"orden": 1, "puntaje": 10}, {"orden": 2, "puntaje": 0}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pregunta.nombre").value("NUEVA PRUEBA"))
                .andExpect(jsonPath("$.pregunta.opciones[0].texto").value("SÍ"))
                .andExpect(jsonPath("$.pregunta.opciones[1].puntaje").value(0.0));

        mvc.perform(get("/api/preguntas").param("competencia", "proy")
                        .param("factor", "alcan").param("nombrePregunta", "nueva pru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", contains("NUEVA PRUEBA")))
                .andExpect(jsonPath("$[0].nombreFactor").value("ALCANCE"))
                .andExpect(jsonPath("$[0].opciones").doesNotExist());
    }
}
