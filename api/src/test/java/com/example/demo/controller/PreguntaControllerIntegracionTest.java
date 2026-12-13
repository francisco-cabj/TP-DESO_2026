package com.example.demo.controller;

import com.example.demo.dao.CandidatoDAO;
import com.example.demo.dao.CompetenciaDAO;
import com.example.demo.dao.ConsultorDAO;
import com.example.demo.dao.CuestionarioDAO;
import com.example.demo.dao.DAOFactory;
import com.example.demo.dao.EvaluacionDAO;
import com.example.demo.dao.FactorDAO;
import com.example.demo.dao.OpcionRespuestaDAO;
import com.example.demo.dao.PreguntaDAOImpl;
import com.example.demo.dao.PuestoDAO;
import com.example.demo.model.Competencia;
import com.example.demo.model.ConjuntoOpciones;
import com.example.demo.model.Factor;
import com.example.demo.model.ItemConjunto;
import com.example.demo.model.Pregunta;
import com.example.demo.repository.PreguntaRepository;
import com.example.demo.service.GestorPreguntas;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// CU 020 y CU 021. Integra las rutas, el gestor, la fábrica y el DAO sin requerir PostgreSQL.
@WebMvcTest(PreguntaController.class)
@Import({GestorPreguntas.class, DAOFactory.class, PreguntaDAOImpl.class})
@MockitoBean(types = {PuestoDAO.class, EvaluacionDAO.class, CuestionarioDAO.class,
        CandidatoDAO.class, ConsultorDAO.class})
class PreguntaControllerIntegracionTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PreguntaRepository preguntaRepository;

    @MockitoBean
    private CompetenciaDAO competenciaDAO;

    @MockitoBean
    private FactorDAO factorDAO;

    @MockitoBean
    private OpcionRespuestaDAO opcionRespuestaDAO;

    @Test
    void crearYBuscarUsanElMismoModeloConDetalleSoloEnElAlta() throws Exception {
        Competencia competencia = Competencia.builder().id(1L).nombre("PROYECTOS").build();
        Factor factor = Factor.builder().id(2L).nombre("ALCANCE").competencia(competencia).build();
        ConjuntoOpciones conjunto = ConjuntoOpciones.builder().id(3L).nombre("SÍ O NO").build();
        conjunto.agregarItem(ItemConjunto.builder().orden(1).descripcion("SÍ").build());
        conjunto.agregarItem(ItemConjunto.builder().orden(2).descripcion("NO").build());
        when(competenciaDAO.buscarPorId(1L)).thenReturn(Optional.of(competencia));
        when(factorDAO.obtenerPorId(2L)).thenReturn(Optional.of(factor));
        when(opcionRespuestaDAO.obtenerPorId(3L)).thenReturn(Optional.of(conjunto));

        mvc.perform(post("/api/preguntas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"idCompetencia":1,"idFactor":2,"idConjuntoOpciones":3,
                         "nombre":"entregas","enunciado":"¿Hubo entregas?",
                         "ponderaciones":[{"orden":2,"puntaje":0},{"orden":1,"puntaje":10}]}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pregunta.idFactor").value(2))
                .andExpect(jsonPath("$.pregunta.nombre").value("ENTREGAS"))
                .andExpect(jsonPath("$.pregunta.opciones[0].texto").value("SÍ"))
                .andExpect(jsonPath("$.pregunta.opciones[0].puntaje").value(10.0));

        var guardada = ArgumentCaptor.forClass(Pregunta.class);
        verify(preguntaRepository).save(guardada.capture());
        when(preguntaRepository.buscarPreguntaPorTexto(null, null, "entreg"))
                .thenReturn(List.of(guardada.getValue()));
        mvc.perform(get("/api/preguntas").param("nombrePregunta", "entreg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("ENTREGAS"))
                .andExpect(jsonPath("$[0].nombreFactor").value("ALCANCE"))
                .andExpect(jsonPath("$[0].nombreCompetencia").value("PROYECTOS"))
                .andExpect(jsonPath("$[0].opciones").doesNotExist());
    }

    @Test
    void crearPregunta_sinDatosConservaTodosLosErroresDelAlta() throws Exception {
        mvc.perform(post("/api/preguntas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"errores":[
                            "El campo Competencia es obligatorio.",
                            "El campo Factor es obligatorio.",
                            "El campo Nombre de Pregunta es obligatorio.",
                            "El campo Pregunta es obligatorio.",
                            "El campo Opción de Respuesta es obligatorio."
                        ]}
                        """, JsonCompareMode.STRICT));

        verifyNoInteractions(preguntaRepository);
    }

    @Test
    void obtenerFactores_sinCompetenciaNoExigeLosFiltrosDeLaGrilla() throws Exception {
        mvc.perform(get("/api/preguntas/factores"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]", JsonCompareMode.STRICT));

        verifyNoInteractions(preguntaRepository);
    }

    @Test
    void buscarPregunta_conTresFiltrosDevuelveLosCamposDeLaGrilla() throws Exception {
        Competencia competencia = Competencia.builder().nombre("GESTIÓN DE PROYECTOS").build();
        Factor factor = Factor.builder().nombre("GESTIÓN DEL ALCANCE").competencia(competencia).build();
        Pregunta pregunta = Pregunta.builder().id(8L).nombre("DESCOMPOSICIÓN WBS")
                .enunciado("¿QUÉ REPRESENTA LA WBS?").descripcion("USO INTERNO").factor(factor).build();
        when(preguntaRepository.buscarPreguntaPorTexto("proy", "alcance", "WbS")).thenReturn(List.of(pregunta));

        mvc.perform(get("/api/preguntas")
                        .param("competencia", " proy ")
                        .param("factor", "alcance ")
                        .param("nombrePregunta", " WbS")
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        [{
                            "id": 8,
                            "nombre": "DESCOMPOSICIÓN WBS",
                            "enunciado": "¿QUÉ REPRESENTA LA WBS?",
                            "nombreFactor": "GESTIÓN DEL ALCANCE",
                            "nombreCompetencia": "GESTIÓN DE PROYECTOS"
                        }]
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void buscarPregunta_sinCoincidenciasDevuelve200ConUnaListaVacia() throws Exception {
        when(preguntaRepository.buscarPreguntaPorTexto(null, null, "inexistente")).thenReturn(List.of());

        mvc.perform(get("/api/preguntas").param("nombrePregunta", "inexistente").param("factor", "  "))
                .andExpect(status().isOk())
                .andExpect(content().json("[]", JsonCompareMode.STRICT));

        verify(preguntaRepository).buscarPreguntaPorTexto(null, null, "inexistente");
    }

    @Test
    void buscarPregunta_sinParametrosDevuelve400ConElMensajeParaElFrontend() throws Exception {
        mvc.perform(get("/api/preguntas"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"errores":["Debe ingresar al menos un criterio de búsqueda."]}
                        """, JsonCompareMode.STRICT));

        verifyNoInteractions(preguntaRepository);
    }

    @Test
    void buscarPregunta_soloConEspaciosDevuelve400SinConsultarElRepositorio() throws Exception {
        mvc.perform(get("/api/preguntas")
                        .param("competencia", "  ").param("factor", "").param("nombrePregunta", "\t"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0]").value("Debe ingresar al menos un criterio de búsqueda."));

        verifyNoInteractions(preguntaRepository);
    }
}
